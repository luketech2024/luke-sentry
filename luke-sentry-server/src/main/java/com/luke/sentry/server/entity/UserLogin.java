package com.luke.sentry.server.entity;

import java.io.Serializable;
import lombok.Data;

@Data
public class UserLogin implements Serializable {

    private String userAccount;

    private String password;
}
