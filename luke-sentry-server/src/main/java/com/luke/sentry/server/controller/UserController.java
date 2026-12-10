package com.luke.sentry.server.controller;

import cn.hutool.core.bean.BeanUtil;
import com.luke.sentry.common.exception.SentryException;
import com.luke.sentry.server.annotation.ApiController;
import com.luke.sentry.server.annotation.ApiRequest;
import com.luke.sentry.server.entity.RespCodeEnum;
import com.luke.sentry.server.entity.UserLogin;
import com.luke.sentry.server.entity.UserRegisterInfo;
import com.luke.sentry.server.service.common.ProjectService;
import com.luke.sentry.server.service.common.UserService;
import com.luke.sentry.server.util.TokenUtil;
import com.luke.sentry.storage.entity.Project;
import com.luke.sentry.storage.entity.User;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@ApiController(urlPath = "/openApi", note = "用户相关")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private ProjectService projectService;

    /**
     * 登录
     * @param userLogin
     */
    @ApiRequest(value = "/user/login", note = "用户登录接口")
    public String login(UserLogin userLogin) {
        User user = userService.findUser(userLogin.getUserAccount());
        if (user != null && userLogin.getPassword().equals(user.getPassword())) {
            return TokenUtil.encode(user);
        } else {
            throw new SentryException(RespCodeEnum.LOGIN_FAILED);
        }
    }


    /**
     * 注册
     * @param info
     * @return
     */
    @ApiRequest(value = "/user/register", note = "用户注册接口")
    public boolean register(UserRegisterInfo info) {
        // 判断用户名是否重复
        User user = userService.findUser(info.getUserAccount());
        if (user != null) {
            log.warn("用户：{}注册失败，账户已存在", info.getUserAccount());
            throw new SentryException(RespCodeEnum.USER_EXISTED);
        }
        // 项目是否存在
        Project projectKey = projectService.getById(info.getProjectKey());
        if (projectKey == null) {
            log.warn("用户：{}注册失败，未找到项目：{}", info.getUserAccount(), info.getProjectKey());
            throw new SentryException(RespCodeEnum.DATA_ERROR);
        }
        user = new User();
        BeanUtil.copyProperties(info, user);
        return userService.save(user);
    }

    @ApiRequest(value = "/projects", note = "获取所有项目")
    public Map<String, String> listProjects() {
        List<Project> list = projectService.list();
        Map<String, String> map = list.stream().collect(Collectors.toMap(k -> k.getProjectKey(), v -> v.getProjectName()));
        return map;
    }
}
