package com.luke.sentry.storage.entity;

import com.baomidou.mybatisplus.annotation.*;
/**
 * Table: app_list
 */
@TableName("app_list")
public class AppList {

    /** 应用名称 */
    private String appName;

    /** 前端：front 、 后台：back */
    private String endPoint;

    /** 应用说明 */
    private String appNote;

    /** 所属项目key */
    private String projectKey;

    /**
     * 应用标签
     */
    private String tags;

    /** 创建时间 */
    private java.util.Date createTime;

    /** 更新时间 */
    private java.util.Date updateTime;

    private Integer retentionDays;


    public String getAppName() {
      return appName;
    }

    public void setAppName(String appName) {
      this.appName = appName;
    }


    public String getEndPoint() {
      return endPoint;
    }

    public void setEndPoint(String endPoint) {
      this.endPoint = endPoint;
    }


    public String getAppNote() {
      return appNote;
    }

    public void setAppNote(String appNote) {
      this.appNote = appNote;
    }


    public String getProjectKey() {
      return projectKey;
    }

    public void setProjectKey(String projectKey) {
      this.projectKey = projectKey;
    }


    public java.util.Date getCreateTime() {
      return createTime;
    }

    public void setCreateTime(java.util.Date createTime) {
      this.createTime = createTime;
    }


    public java.util.Date getUpdateTime() {
      return updateTime;
    }

    public void setUpdateTime(java.util.Date updateTime) {
      this.updateTime = updateTime;
    }


    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getTags() {
        return tags;
    }

    public Integer getRetentionDays() {
        return retentionDays;
    }

    public void setRetentionDays(Integer retentionDays) {
        this.retentionDays = retentionDays;
    }
}
