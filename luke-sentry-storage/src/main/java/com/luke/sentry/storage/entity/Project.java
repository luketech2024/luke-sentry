package com.luke.sentry.storage.entity;

import com.baomidou.mybatisplus.annotation.*;
/**
 * Table: project
 * Desc: 项目，用户与应用按项目隔离
 */
@TableName("project")
public class Project {

    /** 项目key */
    @TableId(value = "project_key", type = IdType.INPUT)
    private String projectKey;

    /** 项目名称 */
    private String projectName;

    public String getProjectKey() {
      return projectKey;
    }

    public void setProjectKey(String projectKey) {
      this.projectKey = projectKey;
    }


    public String getProjectName() {
      return projectName;
    }

    public void setProjectName(String projectName) {
      this.projectName = projectName;
    }

}
