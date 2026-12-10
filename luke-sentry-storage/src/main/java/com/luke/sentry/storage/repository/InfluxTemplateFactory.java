package com.luke.sentry.storage.repository;

import com.luke.sentry.common.exception.SentryException;
import com.luke.sentry.storage.config.SentryProperties;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import javax.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import org.apache.commons.lang3.StringUtils;
import org.influxdb.InfluxDB;
import org.influxdb.InfluxDBFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class InfluxTemplateFactory {

    @Autowired
    private ContinuousQueryService cqService;

    @Autowired
    private SentryProperties properties;

    @PostConstruct
    public void init() {
        // 初始化配置参数
        httpClient.connectTimeout(30, TimeUnit.SECONDS);
        httpClient.readTimeout(300, TimeUnit.SECONDS);
        httpClient.writeTimeout(300, TimeUnit.SECONDS);
    }

    private static final Map<String, InfluxTemplate> cacheMap = new ConcurrentHashMap<>();

    OkHttpClient.Builder httpClient = new OkHttpClient.Builder();

    /**
     * 获取项目对应的 InfluxTemplate（项目未单独配置时使用全局 Influx 配置）
     * @param project 项目标识
     */
    public InfluxTemplate getInfluxTemplate(String project) {
        return cacheMap.computeIfAbsent(project, k -> {
            SentryProperties.Influx cfg = properties.influxOf(project);
            if (StringUtils.isBlank(cfg.getUrl())) {
                log.error("项目：{}，influx url 未配置!", project);
                throw new SentryException("项目 " + project + " 的 influx 配置不完整");
            }
            String url = cfg.getUrl();
            String userName = StringUtils.defaultIfBlank(cfg.getUsername(), null);
            String pwd = StringUtils.defaultIfBlank(cfg.getPassword(), null);
            return new InfluxTemplate(() -> createInfluxDB(url, userName, pwd), cqService, project);
        });
    }

    /**
     * 初始化连接
     * @param url
     * @param userName
     * @param password
     * @return
     */
    private InfluxDB createInfluxDB(String url, String userName, String password) {
        InfluxDB connect;
        if (userName == null) {
            connect = InfluxDBFactory.connect(url, httpClient);
        } else {
            connect = InfluxDBFactory.connect(url, userName, password, httpClient);
        }
        connect.enableGzip();
        return connect;
    }
}
