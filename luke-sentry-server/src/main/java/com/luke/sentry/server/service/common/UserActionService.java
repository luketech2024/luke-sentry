package com.luke.sentry.server.service.common;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.PageUtil;
import cn.hutool.core.util.ReflectUtil;
import com.luke.sentry.common.page.PageResult;
import com.luke.sentry.common.db.ConditionFilter;
import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.server.entity.Constants;
import com.luke.sentry.server.entity.EndPointEnum;
import com.luke.sentry.server.entity.RespCodeEnum;
import com.luke.sentry.server.entity.UserDetailQuery;
import com.luke.sentry.server.entity.front.FrontAgentType;
import com.luke.sentry.server.entity.front.FrontMetaEntity;
import com.luke.sentry.server.entity.request.AdvancedReq;
import com.luke.sentry.server.entity.request.AdvancedType;
import com.luke.sentry.server.entity.request.UserListReq;
import com.luke.sentry.server.entity.resp.UserListResp;
import com.luke.sentry.server.service.common.EndPointService;
import com.luke.sentry.storage.handle.QueryHandler;
import com.luke.sentry.storage.handle.query.DistinctFunc;
import com.luke.sentry.storage.handle.query.FirstFunc;
import com.luke.sentry.storage.handle.query.QueryCondition;
import com.luke.sentry.storage.repository.InfluxTemplate;
import com.luke.sentry.storage.repository.InfluxTemplateFactory;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 用户行为服务类
 */
@Slf4j
@Component
public class UserActionService {

    @Autowired
    private InfluxTemplateFactory influxTemplateFactory;

    @Autowired
    private EndPointService endPointService;

    public PageResult<UserListResp> uvCount(String projectKey, UserListReq req) {
        QueryCondition baseCondition = QueryHandler.buildCondition(req);
        QueryCondition queryCondition = new QueryCondition("type", SqlCondition.eq, "UV");
        queryCondition.and(baseCondition);
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        String dbName = endPointService.getDatabaseName(EndPointEnum.FRONT, req.getAppName());
        return influxTemplate.influxBuild(dbName).page(Constants.front_prefix.concat(FrontAgentType.PV_UV.name().toLowerCase()), queryCondition, req.getPage(), req.getPageSize(), UserListResp.class);
    }

    public List<FrontMetaEntity> detailQuery(String projectKey, UserDetailQuery qry) {
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        List<FrontMetaEntity> frontMetaEntities = Collections.synchronizedList(new ArrayList<>());
        FrontAgentType[] agentTypes;
        if ("*".equals(qry.getAgentType())) {
            agentTypes = FrontAgentType.values();
        } else {
            agentTypes = new FrontAgentType[]{FrontAgentType.getAgentByType(qry.getAgentType())};
        }
        String dbName = endPointService.getDatabaseName(EndPointEnum.FRONT, qry.getAppName());
        QueryCondition queryCondition = QueryHandler.buildCondition(qry);
        Arrays.stream(agentTypes).parallel().forEach(agentType -> {
            try {
                List<? extends FrontMetaEntity> entities = influxTemplate.influxBuild(dbName).query(Constants.front_prefix.concat(agentType.name().toLowerCase()), queryCondition, agentType.getType());
                entities.forEach(f -> f.setUploadType(agentType.name().toLowerCase()));
                frontMetaEntities.addAll(entities);
            } catch (Exception e) {
                log.warn("用户细查异常，原因：{}", e.getMessage());
            }
        });
        frontMetaEntities.sort(Comparator.comparing(FrontMetaEntity::getTime));
        return frontMetaEntities;
    }

    /**
     * 高级搜索
     * @param projectKey
     * @return
     */
    public PageResult<UserListResp> advancedSearch(String projectKey, AdvancedReq req) {
        // 查询条件转换
        AdvancedType advancedType = req.getSearchByType();
        UserListReq condition = advancedType.transCondition(req.getCondition());
        PageResult<UserListResp> resp = new PageResult<>(condition.getPage(), condition.getPageSize());
        QueryCondition queryCondition = QueryHandler.buildCondition(condition);
        queryCondition.setOrderBy(SqlCondition.asc.name());
        queryCondition.setGroupKey("customerKey");
        DistinctFunc distinctFunc = new DistinctFunc("customerKey", "customerKey");
        // 指定查询的列
        Field[] fields = ReflectUtil.getFields(UserListResp.class);
        FirstFunc[] funcs = new FirstFunc[fields.length];
        Arrays.stream(fields).map(Field::getName).map(f -> new FirstFunc(f, f)).collect(Collectors.toList()).toArray(funcs);
        // 查询库名、表名
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        String dbName = endPointService.getDatabaseName(EndPointEnum.FRONT, condition.getAppName());
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbName);
        String tableName = Constants.front_prefix.concat(advancedType.name().toLowerCase());
        List<UserListResp> userPage = influxBuild.func(tableName, queryCondition, UserListResp.class, distinctFunc);
        // 分页控制
        PageUtil.setFirstPageNo(0);
        resp.setTotal(userPage.size());
        userPage = ListUtil.page(condition.getPage() - 1, condition.getPageSize(), userPage);
        resp.setRecords(userPage);
        ConditionFilter userIdFilter = new ConditionFilter();
        userIdFilter.setColumn("customerKey");
        userIdFilter.setType(SqlCondition.eq);
        queryCondition.and(userIdFilter);
        // 并行查询详细信息
        userPage.parallelStream().forEach(user -> {
            // 深克隆对象
            UserListReq userFilter = ObjectUtil.clone(condition);
            userFilter.setCustomerKey(user.getCustomerKey());
            QueryCondition detailCondition = QueryHandler.buildCondition(userFilter);
            detailCondition.setOrderBy(SqlCondition.asc.name());
            UserListResp detail = influxBuild.getOne(tableName, detailCondition, UserListResp.class);
            if (detail != null) {
                // 属性替换
                BeanUtil.copyProperties(detail, user);
            }
        });
        return resp;
    }


    /**
     * 明细记录高级查询
     * @param projectKey
     * @param req
     * @return
     */
    public List<FrontMetaEntity> advancedDetail(String projectKey, AdvancedReq req) {
        // 查询条件转换
        AdvancedType advancedType = req.getSearchByType();
        UserListReq condition = advancedType.transCondition(req.getCondition());
        // 明细查询必须指定：customerKey
        if (condition.getCustomerKey() == null) {
            throw RespCodeEnum.PARAMETER_ERROR.instanceException(",必须指定customerKey");
        }
        QueryCondition queryCondition = QueryHandler.buildCondition(condition);
        // 查询库名、表名
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        String dbName = endPointService.getDatabaseName(EndPointEnum.FRONT, condition.getAppName());
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbName);
        String tableName = Constants.front_prefix.concat(advancedType.name().toLowerCase());
        FrontAgentType agentType = FrontAgentType.getAgentByType(advancedType.name());
        if (agentType == null) {
            log.warn("未找到匹配的agentType={}", advancedType.name());
            throw RespCodeEnum.PARAMETER_ERROR.instanceException(",agentType不匹配");
        }
        Class<? extends FrontMetaEntity> resultType = agentType.getType();
        List<? extends FrontMetaEntity> entities = influxBuild.query(tableName, queryCondition, resultType);
        entities.forEach(f -> f.setUploadType(agentType.name().toLowerCase()));
        return (List<FrontMetaEntity>) entities;
    }
}
