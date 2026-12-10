package com.luke.sentry.server.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.luke.sentry.common.exception.SentryException;
import com.luke.sentry.server.config.NoticeProperties;
import com.luke.sentry.server.entity.IndexDateUnit;
import com.luke.sentry.server.service.Sender;
import com.luke.sentry.server.service.common.UserService;
import com.luke.sentry.server.util.AsyncExecutor;
import com.luke.sentry.storage.entity.AlerterRule;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 微信通知
 */
@Slf4j
@Component
public class WeChatSender implements Sender {

    private static final int timeout = 60 * 1000;

    /**
     * 微信用户数据缓存
     */
    private static final Map<String, String> weChatUser = new ConcurrentHashMap<>();

    /**
     * 获取accessToken地址
     */
    private static final String accessTokenUrl = "https://qyapi.weixin.qq.com/cgi-bin/gettoken?corpid=%s&corpsecret=%s";

    /**
     * 获取部门地址
     */
    private static final String departmentListUrl = "https://qyapi.weixin.qq.com/cgi-bin/department/list?access_token=%s";

    /**
     * 获取人员信息地址
     */
    private static final String userSimpleListUrl = "https://qyapi.weixin.qq.com/cgi-bin/user/simplelist?access_token=%s&department_id=%s";

    /**
     * 发送卡片消息
     */
    private static final String cardMsgUrl = "https://qyapi.weixin.qq.com/cgi-bin/message/send?access_token=%s";

    /**
     * token刷新时间，官方默认两小时过期，缓存1小时
     */
    private static final int TOKEN_REFRESH_TIME = 3600 * 1000;

    /**
     * token最好刷新时间
     */
    private volatile long lastUpdateTime = System.currentTimeMillis();

    /**
     * access token 缓存，频繁请求获取access token 会报 45009
     */
    private volatile String ACCESS_TOKEN_CACHE;

    @Autowired
    private UserService userService;

    @Autowired
    private NoticeProperties noticeProperties;

    private boolean configured() {
        NoticeProperties.WeChat cfg = noticeProperties.getWechat();
        return StringUtils.isNoneBlank(cfg.getCorpId(), cfg.getCorpSecret()) && cfg.getAgentId() != null;
    }

    @PostConstruct
    public void init() {
        if (!configured()) {
            log.info("企业微信通知未配置（luke-sentry.notice.wechat.*），跳过加载通讯录");
            return;
        }
        // 异步加载微信用户信息
        AsyncExecutor.executor.submit(() -> loadUser());
    }

    /**
     * 消息模板
     */
    private static final String msg_temp="{\n" +
            "  \"touser\": \"%s\",\n" +
            "  \"toparty\": \"PartyID1 | PartyID2\",\n" +
            "  \"msgtype\": \"textcard\",\n" +
            "  \"agentid\": %s,\n" +
            "  \"textcard\": {\n" +
            "    \"title\": \"%s\",\n" +
            "    \"description\": \"<div class=\\\"normal\\\">时间：%s</div>\n<div class=\\\"normal\\\">应用：%s</div>\n" +
            "<div class=\\\"normal\\\">接口：%s</div>\n" +
            "<div class=\\\"normal\\\">频次: %s</div>\n" +
            "<div class=\\\"highlight\\\">最近Tid：%s</div>\n\",\n" +
            "    \"url\": \"%s\",\n" +
            "    \"btntxt\": \"更多\"\n" +
            "  },\n" +
            "  \"enable_id_trans\": 0,\n" +
            "  \"enable_duplicate_check\": 0,\n" +
            "  \"duplicate_check_interval\": 1800\n" +
            "}";

    @Override
    public boolean sent(String hitCount, AlerterRule rule, String lastTid) {
        if (!configured()) {
            log.warn("企业微信通知未配置（luke-sentry.notice.wechat.*），告警：{}", rule.getAlerterName());
            return false;
        }
        // 接收的用户列表
        List<String> realNameList = userService.getRealName(rule.getNoticeUsers());
        List<String> toUserList = realNameList.stream().map(this::getWeChatUser).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(toUserList)) {
            log.warn("微信通知失败，通过真实姓名：{}，未找到微信号。", JSONObject.toJSONString(realNameList));
            return false;
        }
        String accessToken = getAccessToken();
        String toUserStr = toUserList.stream().filter(f -> StringUtils.isNotBlank(f)).collect(Collectors.joining("|"));
        String now = DateUtil.now();
        String body = String.format(msg_temp, toUserStr, noticeProperties.getWechat().getAgentId(), rule.getAlerterName(), now, rule.getAppName(), rule.getTargetKey(), rule.getCheckNumber() + IndexDateUnit.getMsg(rule.getCheckCycle()) + hitCount + "次", lastTid, noticeProperties.getConsoleUrl());
        log.info("发送微信消息通知：{}", body);
        String resp = HttpUtil.post(String.format(cardMsgUrl, accessToken), body, timeout);
        log.info("微信通知响应：{}", resp);
        return true;
    }

    /**
     * 根据用户名查找微信号
     * @param name
     * @return
     */
    public String getWeChatUser(String name) {
        String weChatUserId = weChatUser.get(name);
        if (StringUtils.isBlank(weChatUserId)) {
            loadUser();
            return weChatUser.get(name);
        }
        return weChatUserId;
    }

    /**
     * 获取AccessToken, 单次获取的Token两小时有效，多服务两小时获取的Token也会相同
     * @return
     */
    public synchronized String getAccessToken() {
        String accessToken = ACCESS_TOKEN_CACHE;
        if (StringUtils.isBlank(accessToken) || (System.currentTimeMillis() - lastUpdateTime) > TOKEN_REFRESH_TIME) {
            try {
                NoticeProperties.WeChat cfg = noticeProperties.getWechat();
                String accessTokenResp = HttpUtil.get(String.format(accessTokenUrl, cfg.getCorpId(), cfg.getCorpSecret()), timeout);
                accessToken = JSONObject.parseObject(accessTokenResp).getString("access_token");
                if (StringUtils.isNotBlank(accessToken)) {
                    ACCESS_TOKEN_CACHE = accessToken;
                    lastUpdateTime = System.currentTimeMillis();
                }
            } catch (Exception e) {
                log.error("获取微信AccessToken异常，原因：", e);
            }
        }
        return accessToken;
    }

    /**
     * 获取微信用户信息
     */
    public synchronized void loadUser() {
        long startTime = System.currentTimeMillis();
        try {
            String accessToken = getAccessToken();
            if (accessToken == null) {
                throw new SentryException("未获取到AccessToken");
            }
            // 获取部门
            String departmentResp = HttpUtil.get(String.format(departmentListUrl, accessToken), timeout);
            JSONObject departmentJson = JSONObject.parseObject(departmentResp);
            List<String> departmentIds = departmentJson.getJSONArray("department").stream().map(m -> JSONObject.parseObject(m.toString())).map(m -> m.getString("id")).collect(Collectors.toList());
            // 查找用户ID
            departmentIds.parallelStream().forEach(depId -> {
                String userResp = HttpUtil.get(String.format(userSimpleListUrl, accessToken, depId), timeout);
                JSONObject userJson = JSONObject.parseObject(userResp);
                userJson.getJSONArray("userlist").stream().map(m -> JSONObject.parseObject(m.toString())).forEach(f -> {
                    weChatUser.put(f.getString("name"), f.getString("userid"));
                });
            });
            log.info("初始化微信用户数：{}, 耗时：{}ms", weChatUser.size(), (System.currentTimeMillis() - startTime));
        } catch (Exception e) {
            log.error("获取微信用户异常，原因：", e);
        }
    }
}
