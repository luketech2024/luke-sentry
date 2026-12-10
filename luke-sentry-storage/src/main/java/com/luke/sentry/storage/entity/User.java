package com.luke.sentry.storage.entity;

import com.baomidou.mybatisplus.annotation.*;
import java.io.Serializable;

/**
 * Table: sys_user
 */
@TableName("sys_user")
public class User implements Serializable {

    /** 主键id */
    @TableId(value = "id", type = IdType.INPUT)
    private Integer id;

    /** 用户账号 */
    private String userAccount;

    /** 真实名称 */
    private String realName;

    /**
     * 手机号
     */
    private String phoneNumber;

    /** 登录密码 */
    private String password;

    /** 项目 */
    private String projectKey;

    /** 创建时间 */
    private java.util.Date createTime;

    /** 更新时间 */
    private java.util.Date updateTime;



    public Integer getId() {
      return id;
    }

    public void setId(Integer id) {
      this.id = id;
    }


    public String getUserAccount() {
      return userAccount;
    }

    public void setUserAccount(String userAccount) {
      this.userAccount = userAccount;
    }


    public String getRealName() {
      return realName;
    }

    public void setRealName(String realName) {
      this.realName = realName;
    }


    public String getPassword() {
      return password;
    }

    public void setPassword(String password) {
      this.password = password;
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

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }
}
