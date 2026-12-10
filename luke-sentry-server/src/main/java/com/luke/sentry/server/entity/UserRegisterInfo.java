package com.luke.sentry.server.entity;

import java.io.Serializable;
import javax.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class UserRegisterInfo implements Serializable {

    /**
     * 用户账号
     */
    @NotEmpty(message = "用户账号不能为空")
    private String userAccount;

    /** 真实名称 */
    @NotEmpty(message = "真实名称不能为空")
    private String realName;

    /**
     * 手机号
     */
    @NotEmpty(message = "手机号不能为空")
    private String phoneNumber;

    /** 登录密码 */
    @NotEmpty(message = "登录密码不能为空")
    private String password;

    /** 项目 */
    @NotEmpty(message = "项目不能为空")
    private String projectKey;
}
