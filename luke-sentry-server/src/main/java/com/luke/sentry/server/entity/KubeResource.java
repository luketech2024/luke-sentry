package com.luke.sentry.server.entity;

/**
 * k8s 资源信息
 */
public class KubeResource {

    /**
     * 申请的资源大小
     */
    private String requests;

    /**
     * 最大资源限制
     */
    private String limits;

    /**
     * 使用大小
     */
    private String usage;

}
