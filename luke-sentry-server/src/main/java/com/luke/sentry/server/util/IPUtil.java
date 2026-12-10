package com.luke.sentry.server.util;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.resource.ClassPathResource;
import io.netty.handler.codec.http.HttpHeaders;
import java.util.Arrays;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.lionsoul.ip2region.DataBlock;
import org.lionsoul.ip2region.DbConfig;
import org.lionsoul.ip2region.DbSearcher;

@Slf4j
public class IPUtil {

    private static String ip_api = "http://ip-api.com/json/%s?lang=zh-CN";

    private static String ip_ws_api = "http://ip.ws.126.net/ipquery?ip=%s";

    private static String ip_taobao_api = "https://ip.taobao.com/outGetIpInfo?ip=%s";

    private static final String UNKNOWN = "unknown";

    private static final String DEFAULT_ADDRESS = "未知";

    private static final String local = "127.0.0.1";

    private static DbSearcher dbSearcher;

    static {
        try {
            ClassPathResource dbPath = new ClassPathResource("classpath:ip2region.db");
            DbConfig dbConfig = new DbConfig();
            dbSearcher = new DbSearcher(dbConfig, IoUtil.readBytes(dbPath.getStream()));
        } catch (Exception e) {
            log.error("ip2region 加载异常", e);
        }
    }

    public static String getClientIP(HttpHeaders headers) {
        String ip = null;

        //X-Forwarded-For：Squid 服务代理
        String ipAddresses = headers.get("x-forwarded-for");

        if (ipAddresses == null || ipAddresses.length() == 0 || UNKNOWN.equalsIgnoreCase(ipAddresses)) {
            //Proxy-Client-IP：apache 服务代理
            ipAddresses = headers.get("proxy-client-ip");
        }

        if (ipAddresses == null || ipAddresses.length() == 0 || UNKNOWN.equalsIgnoreCase(ipAddresses)) {
            //WL-Proxy-Client-IP：weblogic 服务代理
            ipAddresses = headers.get("wl-proxy-client-ip");
        }

        if (ipAddresses == null || ipAddresses.length() == 0 || UNKNOWN.equalsIgnoreCase(ipAddresses)) {
            //HTTP_CLIENT_IP：有些代理服务器
            ipAddresses = headers.get("http_client_ip");
        }

        if (ipAddresses == null || ipAddresses.length() == 0 || UNKNOWN.equalsIgnoreCase(ipAddresses)) {
            //X-Real-IP：nginx服务代理
            ipAddresses = headers.get("x-real-ip");
        }

        //有些网络通过多层代理，那么获取到的ip就会有多个，一般都是通过逗号（,）分割开来，并且第一个ip为客户端的真实IP
        if (ipAddresses != null && ipAddresses.length() != 0) {
            ip = Arrays.stream(ipAddresses.split(",")).filter(f -> !f.equals(local)).findFirst().orElseGet(() -> local);
        }
        return ip;
    }

    /**
     * 获取服务端IP
     * @param headers
     * @return
     */
    public static String getServerIP(HttpHeaders headers) {
        String serverIP = "0.0.0.0";
        //X-Forwarded-For：Squid 服务代理
        String ipAddresses = headers.get("x-forwarded-for");
        if (StringUtils.isNotBlank(ipAddresses)) {
            if (ipAddresses.contains(",")) {
                serverIP = ipAddresses.substring(ipAddresses.lastIndexOf(",") + 1);
            } else {
                serverIP = ipAddresses;
            }
        }
        return serverIP;
    }

    /**
     * 根据IP获取真实地址 国家-省份-地区
     * @param ip
     * @return
     */
    public static String getAddress(String ip) {
        if (StringUtils.isBlank(ip) ||  UNKNOWN.equals(ip) || local.equals(ip)) {
            return DEFAULT_ADDRESS;
        }
        try {
            DataBlock dataBlock = dbSearcher.memorySearch(ip);
            if (dataBlock != null && StringUtils.isNotBlank(dataBlock.getRegion())) {
                // 中国|0|广东省|深圳市|电信
                String[] region = dataBlock.getRegion().split("\\|");
                if (region.length >= 4) {
                    if (StringUtils.isBlank(region[2]) || "0".equals(region[2])) {
                        region[2] = DEFAULT_ADDRESS;
                    }
                    String city = region[2].concat("-").concat(region[3]);
                    return city;
                }
            }
        } catch (Exception e) {
            log.info("通过IP获取地址异常，原因：{}", e.getMessage());
        }
        return DEFAULT_ADDRESS;
    }
}
