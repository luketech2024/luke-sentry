package com.luke.sentry.server.service.common;

import com.luke.sentry.storage.config.SentryProperties;
import java.util.Date;
import org.apache.commons.lang3.StringUtils;
import org.springframework.dao.DuplicateKeyException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.luke.sentry.server.entity.AppRetention;
import com.luke.sentry.server.entity.Constants;
import com.luke.sentry.server.entity.EndPointEnum;
import com.luke.sentry.storage.entity.AppList;
import com.luke.sentry.storage.repository.InfluxTemplate;
import com.luke.sentry.storage.repository.InfluxTemplateFactory;
import com.luke.sentry.storage.repository.mapper.AppListMapper;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class AppListService extends AbstractCacheBuilder<AppListMapper, AppList> {

    @Autowired
    private EndPointService endPointService;

    @Autowired
    private InfluxTemplateFactory influxTemplateFactory;

    @Autowired
    private SentryProperties sentryProperties;

    /** 自动登记应用的默认数据保留天数 */
    private static final int DEFAULT_RETENTION_DAYS = 7;

    /**
     * 通过应用名称获取所属项目
     * @param appName
     * @return
     */
    public String getProjectKey(String appName) {
        AppList appList = (AppList) get(appName);
        return appList == null ? null : appList.getProjectKey();
    }

    /**
     * 采集数据时解析应用所属项目。应用未登记且配置了 luke-sentry.auto-register-project 时，
     * 自动把应用登记到该项目；否则返回 null（数据将被丢弃）。
     */
    public String resolveProjectKey(String appName, EndPointEnum endPoint) {
        String projectKey = getProjectKey(appName);
        if (projectKey != null || StringUtils.isBlank(appName)) {
            return projectKey;
        }
        String autoProject = sentryProperties.getAutoRegisterProject();
        if (StringUtils.isBlank(autoProject)) {
            return null;
        }
        AppList app = new AppList();
        app.setAppName(appName);
        app.setProjectKey(autoProject);
        app.setAppNote(appName);
        app.setEndPoint(endPoint.name().toLowerCase());
        app.setRetentionDays(DEFAULT_RETENTION_DAYS);
        app.setCreateTime(new Date());
        try {
            save(app);
            log.info("应用 {} 未登记，已自动归入项目 {}", appName, autoProject);
            push("add", appName);
        } catch (DuplicateKeyException e) {
            // 其他实例或线程已完成登记
            log.debug("应用 {} 已被并发登记", appName);
        }
        refresh(appName);
        return getProjectKey(appName);
    }

    public AppList getAppByName(String appName) {
        AppList appList = (AppList) get(appName);
        return appList;
    }

    public boolean deleteByAppName(String appName) {
        LambdaQueryWrapper<AppList> queryWrapper = new LambdaQueryWrapper<AppList>()
                .eq(AppList::getAppName, appName);
        boolean result = remove(queryWrapper);
        if (result) {
            push("delete", appName);
        }
        return result;
    }

    public List<AppList> getAppByEndpoint(EndPointEnum pointEnum) {
        LambdaQueryWrapper<AppList> queryWrapper = new LambdaQueryWrapper<AppList>().eq(AppList::getEndPoint, pointEnum.name().toLowerCase());
        return list(queryWrapper);
    }

    /**
     * 根据项目和终端查找应用列表
     * @param projectKey
     * @param pointEnum
     * @return
     */
    public List<AppList> list(String projectKey, EndPointEnum pointEnum) {
        LambdaQueryWrapper<AppList> queryWrapper = new LambdaQueryWrapper<AppList>()
                .eq(AppList::getProjectKey, projectKey).eq(AppList::getEndPoint, pointEnum.name().toLowerCase());
        return list(queryWrapper);
    }

    public Map<String, String> getApiList(String projectKey, String appName) {
        Map<String, String> result = new HashMap<>();
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        String databaseName = endPointService.getDatabaseName(EndPointEnum.BACK, appName);
        List<String> apiList = influxTemplate.influxBuild(databaseName).getAllTab();
        result.putAll(apiList.parallelStream().filter(f -> f.startsWith(Constants.api_prefix))
                .collect(Collectors.toConcurrentMap(k -> k.substring(Constants.api_prefix.length()),
                        v -> influxTemplate.influxBuild(databaseName).last(v, "apiNote"),
                        (oldKey, newKey) -> newKey)));
        return result;
    }

    @Override
    public AppList loadData(String appName) {
        LambdaQueryWrapper<AppList> queryWrapper = new LambdaQueryWrapper<AppList>().eq(AppList::getAppName, appName);
        return getOne(queryWrapper);
    }


    public boolean setAppRetention(AppRetention appRetention) {
        LambdaUpdateWrapper<AppList> updateWrapper = new LambdaUpdateWrapper<AppList>()
                .set(AppList::getRetentionDays, appRetention.getRetentionDays()).eq(AppList::getAppName, appRetention.getAppName());
        return update(updateWrapper);
    }

}
