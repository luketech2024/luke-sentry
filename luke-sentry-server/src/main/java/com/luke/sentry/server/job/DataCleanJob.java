package com.luke.sentry.server.job;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.server.entity.Constants;
import com.luke.sentry.server.entity.EndPointEnum;
import com.luke.sentry.server.service.common.AppListService;
import com.luke.sentry.server.service.common.ProjectService;
import com.luke.sentry.server.service.common.EndPointService;
import com.luke.sentry.server.service.common.UserContext;
import com.luke.sentry.storage.entity.AppList;
import com.luke.sentry.storage.entity.Project;
import com.luke.sentry.storage.handle.query.QueryCondition;
import com.luke.sentry.storage.repository.InfluxTemplate;
import com.luke.sentry.storage.repository.InfluxTemplateFactory;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 后端数据清理
 */
@Slf4j
@Component
public class DataCleanJob {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private AppListService appListService;

    @Autowired
    private EndPointService endPointService;

    @Autowired
    private InfluxTemplateFactory influxTemplateFactory;

    /**
     * 按应用配置的保留天数清理 Influx 历史数据
     */
    public void execute() {
        List<Project> projects = projectService.list();
        List<AppList> apps = new ArrayList<>();
        for (Project project : projects) {
             apps.addAll(appListService.list(project.getProjectKey(), EndPointEnum.BACK));
             apps.addAll(appListService.list(project.getProjectKey(), EndPointEnum.FRONT));
        }
        apps.parallelStream().forEach(app -> {
            try {
                // 计算应用数据过期时间
                Date begDay = DateUtil.offsetDay(new Date(), -app.getRetentionDays());
                QueryCondition deleteCondition = new QueryCondition("time", SqlCondition.lt, DateUtil.format(begDay, "yyyy-MM-dd"));
                InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(app.getProjectKey());
                String databaseName = endPointService.getDatabaseName(EndPointEnum.valueOf(app.getEndPoint().toUpperCase()), app.getAppName());
                InfluxTemplate.Builder influxClient = influxTemplate.influxBuild(databaseName);
                List<String> apiList = influxClient.getAllTab();
                apiList.stream().filter(f -> f.startsWith(Constants.api_prefix) || f.startsWith(Constants.front_prefix)).forEach(tab -> {
                    influxClient.delete(tab, deleteCondition);
                    log.info("完成表：{} 数据清理，条件：{}", tab, deleteCondition);
                });
            } catch (Exception e) {
                log.error("清理应用：{} 历史数据出现异常，原因", JSON.toJSONString(app), e);
            }

        });
    }

}
