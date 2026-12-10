package com.luke.sentry.sdk.utils;

import com.luke.sentry.sdk.config.SentryConfig;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class AppUtil {

    private static final Map<String, String> monitor = new ConcurrentHashMap<>();

    private static String appName;

    private static String InstanceName;

    /**
     * 核心业务接口注解类
     */
    public static final String API_MONITOR_ANNOTATION = "com.luke.sentry.sdk.annotation.ApiMonitor";

    public static final String HTTP_MONITOR_ANNOTATION = "com.luke.sentry.sdk.annotation.HttpMonitor";

    /**
     * 获取应用名称
     * @return
     */
    public static String getAppName() {
        if (appName == null) {
            appName = SentryConfig.appName();
        }
        return appName;
    }

    /**
     * 获取实例名称
     * @return
     */
    public static String getInstanceName() {
        if (InstanceName == null) {
            // 默认为当前服务名
            InstanceName = "未知实例";
            try {
                InstanceName = InetAddress.getLocalHost().getHostName();
            } catch (Exception e) {
                // 忽略异常
            }
        }
        return InstanceName;
    }

    public static void addMonitorApi(String name, String note) {
        monitor.put(name, name);
    }

    public static String getHostIP() {
        try{
            Enumeration<NetworkInterface> allNetInterfaces = NetworkInterface.getNetworkInterfaces();
            while (allNetInterfaces.hasMoreElements()){
                NetworkInterface netInterface = (NetworkInterface) allNetInterfaces.nextElement();
                Enumeration<InetAddress> addresses = netInterface.getInetAddresses();
                while (addresses.hasMoreElements()){
                    InetAddress ip = (InetAddress) addresses.nextElement();
                    if (ip != null
                            && ip instanceof Inet4Address
                            && !ip.isLoopbackAddress() //loopback地址即本机地址，IPv4的loopback范围是127.0.0.0 ~ 127.255.255.255
                            && ip.getHostAddress().indexOf(":")==-1){
                        return ip.getHostAddress();
                    }
                }
            }
        }catch(Exception e){
            e.printStackTrace();
        }
        return "127.0.0.1";
    }
}
