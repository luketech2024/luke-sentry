package com.luke.sentry.server.entity;

import java.io.Serializable;
import javax.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class UserInfoModify implements Serializable {

    /**
     * 真实名称
     */
    @NotEmpty(message = "真实名称不能为空")
    private String realName;

    /**
     * 手机号
     */
    @NotEmpty(message = "手机号不能为空")
    private String phoneNumber;

    private String oldPwd;

    private String newPwd;
}
