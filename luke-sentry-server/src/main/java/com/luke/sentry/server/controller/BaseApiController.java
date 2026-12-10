package com.luke.sentry.server.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.luke.sentry.server.annotation.ApiController;
import com.luke.sentry.server.annotation.ApiRequest;
import com.luke.sentry.server.entity.*;
import com.luke.sentry.server.service.common.AppListService;
import com.luke.sentry.server.service.common.UserContext;
import com.luke.sentry.server.service.common.UserService;
import com.luke.sentry.storage.entity.AppList;
import com.luke.sentry.storage.entity.User;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@ApiController(urlPath = "/api/base", note = "基础信息")
public class BaseApiController {

    @Autowired
    private AppListService appListService;

    @Autowired
    private UserService userService;

    @ApiRequest(value = "/backApps", note = "获取后端应用列表")
    public Map<String, String> getBackAppList() {
        List<AppList> apps = appListService.list(UserContext.get().getProjectKey(), EndPointEnum.BACK);
        Map<String, String> map = apps.stream().collect(Collectors.toMap(k -> k.getAppName(), v -> v.getAppNote()));
        return map;
    }

    @ApiRequest(value = "/frontApps", note = "获取前端应用列表")
    public Map<String, String> getFrontAppList() {
        List<AppList> apps = appListService.list(UserContext.get().getProjectKey(), EndPointEnum.FRONT);
        Map<String, String> map = apps.stream().collect(Collectors.toMap(k -> k.getAppName(), v -> v.getAppNote()));
        return map;
    }

    @ApiRequest(value = "/backApi", note = "获取后端接口列表")
    public Map<String, String> getApiList(String appName) {
        return appListService.getApiList(UserContext.get().getProjectKey(), appName);
    }

    @ApiRequest(value = "/ruleOpt", note = "获取运算符")
    public Map<String, String> getRuleOpt() {
        return Arrays.stream(RuleOperator.values()).collect(Collectors.toMap(k -> k.getCode(), v -> v.getDescribe()));
    }

    @ApiRequest(value = "/backRuleField", note = "获取后端规则字段")
    public Map<String, String> getBackRuleField() {
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("args", "请求参数");
        fieldMap.put("returnVal", "响应结果");
        fieldMap.put("elpasedTime", "处理耗时");
        fieldMap.put("failureReason", "异常堆栈");
        return fieldMap;
    }

    @ApiRequest(value = "/dateUnit", note = "时间单位")
    public Map<String, String> dateUnit() {
        return Arrays.stream(IndexDateUnit.values()).collect(Collectors.toMap(k -> k.name(), v -> v.getMsg()));
    }

    @ApiRequest(value = "/noticeMethod", note = "通知方式")
    public Map<String, String> noticeMethod() {
        return Arrays.stream(NoticeMethod.values()).collect(Collectors.toMap(k -> k.name(), v -> v.getMsg()));
    }

    @ApiRequest(value = "/projectUsers", note = "获取当前项目所有用户")
    public Map<String, String> groupUsers() {
        Map<String, String> userMap = new HashMap<>();
        LambdaQueryWrapper<User> wrapper = new QueryWrapper<User>().lambda().eq(User::getProjectKey, UserContext.get().getProjectKey());
        List<User> userList = userService.list(wrapper);
        if (userList != null) {
            userMap = userList.stream().collect(Collectors.toMap(k -> String.valueOf(k.getId()), v -> v.getRealName()));
        }
        return userMap;
    }

    @ApiRequest(value = "/getUser", note = "获取当前登录用户信息")
    public User getUser() {
        User user = UserContext.get();
        User crtUser = ObjectUtil.clone(user);
        crtUser.setPassword("");
        return crtUser;
    }

    /**
     * 修改用户信息
     * @param info
     * @return
     */
    @ApiRequest(value = "/user/modify", note = "用户资料修改")
    public boolean userModify(UserInfoModify info) {
        // 令牌中不含密码，需从数据库加载当前用户
        User user = userService.getById(UserContext.get().getId());
        user.setRealName(info.getRealName());
        user.setPhoneNumber(info.getPhoneNumber());
        // 密码修改
        if (StringUtils.isNotBlank(info.getNewPwd())) {
            if (user.getPassword().equals(info.getOldPwd())) {
                user.setPassword(info.getNewPwd());
            } else {
                throw RespCodeEnum.OLD_PWD_ERROR.instanceException();
            }
        }
        return userService.updateById(user);
    }

    @ApiRequest(value = "/addApp", note = "新增应用")
    public boolean addApp(AppInfo appInfo) {
        AppList app = appListService.getAppByName(appInfo.getAppName());
        if (app != null) {
            throw RespCodeEnum.APP_EXISTED.instanceException();
        } else {
            AppList appList = new AppList();
            appList.setAppName(appInfo.getAppName());
            appList.setProjectKey(UserContext.get().getProjectKey());
            appList.setAppNote(appInfo.getAppNote());
            appList.setEndPoint(appInfo.getEndPoint().toLowerCase());
            appList.setTags(appInfo.getTags());
            return appListService.save(appList);
        }
    }

    @ApiRequest(value = "/getAppInfo", note = "获取应用详情")
    public AppInfo getAppInfo(String appName) {
        AppList app = appListService.loadData(appName);
        return BeanUtil.copyProperties(app, AppInfo.class);
    }

    /**
     * 设置应用保留期限
     * @return
     */
    @ApiRequest(value = "/app/setRetention", note = "设置应用数据保留期限")
    public boolean setAppRetention(AppRetention appRetention) {
        return appListService.setAppRetention(appRetention);
    }

    @ApiRequest(value = "/deleteApp", note = "删除应用")
    public boolean addApp(String appName) {
        return appListService.deleteByAppName(appName);
    }

    @ApiRequest(value = "/thresholdType", note = "阈值类型")
    public Map<String, String> thresholdType() {
        return Arrays.stream(ThresholdTypeEnum.values()).collect(Collectors.toMap(k -> k.name(), v -> v.getDesc()));
    }

}
