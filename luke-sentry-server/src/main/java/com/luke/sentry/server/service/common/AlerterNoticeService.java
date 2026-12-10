package com.luke.sentry.server.service.common;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.luke.sentry.server.entity.*;
import com.luke.sentry.server.service.Sender;
import com.luke.sentry.storage.entity.AlerterNotice;
import com.luke.sentry.storage.entity.AlerterRule;
import com.luke.sentry.storage.repository.mapper.AlerterNoticeMapper;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AlerterNoticeService extends ServiceImpl<AlerterNoticeMapper, AlerterNotice> {

    @Autowired
    private List<Sender> senderList;

    private static final String msg = "应用：%s，接口：%s，异常规则：%s，%s内，出现%s次，最近Tid：%s，请关注！";

    public boolean notice(String hitCount, Date checkTime, AlerterRule alerterRule, String lastTid) {
        AlerterNotice notice = new AlerterNotice();
        notice.setId(IdUtil.fastSimpleUUID());
        notice.setNoticeMethod(alerterRule.getNoticeMethod());
        notice.setAlerterRule(alerterRule.getId());
        notice.setTitle(alerterRule.getAlerterName());
        notice.setCheckTime(checkTime);
        notice.setNoticeStatus(0);
        notice.setNoticeUsers(alerterRule.getNoticeUsers());
        String checkCycleStr = alerterRule.getCheckNumber() + IndexDateUnit.getMsg(alerterRule.getCheckCycle());
        notice.setMsgInfo(String.format(msg, alerterRule.getAppName(), alerterRule.getTargetKey(), alerterRule.getAlerterName(), checkCycleStr, hitCount, lastTid));
        save(notice);
        try {
            // 发送通知
            send(alerterRule, notice, hitCount, lastTid);
        } catch (Exception e) {
            log.error("发送告警通知异常, 通知内容：{}, 原因：{}", JSON.toJSONString(notice), e);
        }
        return true;
    }


    public boolean noticeMsg(String hitCount, Date checkTime, AlerterRule alerterRule,String msgInfo, String lastTid) {
        AlerterNotice notice = new AlerterNotice();
        notice.setId(IdUtil.fastSimpleUUID());
        notice.setNoticeMethod(alerterRule.getNoticeMethod());
        notice.setAlerterRule(alerterRule.getId());
        notice.setTitle(alerterRule.getAlerterName());
        notice.setCheckTime(checkTime);
        notice.setNoticeStatus(0);
        notice.setNoticeUsers(alerterRule.getNoticeUsers());
        notice.setMsgInfo(msgInfo);
        save(notice);
        try {
            // 发送通知
            send(alerterRule, notice, hitCount, lastTid);
        } catch (Exception e) {
            log.error("发送告警通知异常, 通知内容：{}, 原因：{}", JSON.toJSONString(notice), e);
        }
        return true;
    }


    /**
     * 重复检查 true 重复，false 不重复
     * @param ruleId
     * @param targetKey
     * @param beforeDate
     * @return
     */
    public boolean duplicateCheck(Integer ruleId, String targetKey, Date beforeTime) {
        LambdaQueryWrapper<AlerterNotice> queryWrapper = new LambdaQueryWrapper<AlerterNotice>()
                .eq(AlerterNotice::getAlerterRule, ruleId)
                .ge(AlerterNotice::getCreateTime, DateUtil.format(beforeTime, DatePattern.NORM_DATETIME_PATTERN))
                .like(AlerterNotice::getMsgInfo, targetKey);
        long count = count(queryWrapper);
        if (count > 0) return true;
        return false;
    }



    /**
     * 发送
     * @param alerterRule
     * @param notice
     */
    private void send(AlerterRule alerterRule, AlerterNotice notice, String hitCount, String lastTid) {
        NoticeMethod noticeMethod = NoticeMethod.valueOf(alerterRule.getNoticeMethod().toUpperCase());
        for (Sender sender : senderList) {
            if (sender.getClass().getName().equals(noticeMethod.getSenderCls().getName())) {
                boolean sentResult = sender.sent(hitCount, alerterRule, lastTid);
                notice.setNoticeStatus(sentResult ? 1 : 2);
                break;
            }
        }
        LambdaUpdateWrapper<AlerterNotice> updateWrapper = new UpdateWrapper<AlerterNotice>().lambda().eq(AlerterNotice::getId, notice.getId()).set(AlerterNotice::getNoticeStatus, notice.getNoticeStatus());
        update(updateWrapper);
    }

    /**
     * 查询已读/未读数据
     * @param userId
     * @param page
     * @param pageSize
     * @return
     */
    public Page<AlerterNotice> isRead(int readFlag, Integer userId, int page, Integer pageSize) {
        String lastSql = "Where find_in_set(%s, notice_users) and %s find_in_set(%s, read_users) order by create_time desc";
        lastSql = String.format(lastSql, String.valueOf(userId), readFlag == 0 ? "not":"", String.valueOf(userId));
        QueryWrapper<AlerterNotice> queryWrapper = new QueryWrapper<AlerterNotice>().last(lastSql);
        Page<AlerterNotice> pageQry = new Page<>(page, pageSize);
        pageQry = page(pageQry, queryWrapper);
        return pageQry;
    }

    /**
     * 消息读取
     * @param userId
     * @param msgId
     * @return
     */
    public boolean read(Integer userId, String msgId) {
        String setSql = " read_users = concat(%s, ',', read_users) ";
        setSql = String.format(setSql, String.valueOf(userId));
        LambdaUpdateWrapper<AlerterNotice> updateWrapper = new UpdateWrapper<AlerterNotice>().lambda().setSql(setSql).eq(AlerterNotice::getId, msgId);
        return update(updateWrapper);
    }

    public RealTimeMessage readRealTime(Integer userId, String offSet) {
        RealTimeMessage result = new RealTimeMessage();
        result.setMsgList(new ArrayList<>());
        String lastSql = String.format(" and find_in_set(%s, notice_users) and not find_in_set(%s, read_users) order by off_set", String.valueOf(userId), String.valueOf(userId));
        int ofst = NumberUtils.toInt(offSet, 0);
        List<AlerterNotice> list;
        if (ofst > 0) {
            LambdaQueryWrapper<AlerterNotice> queryWrapper = new QueryWrapper<AlerterNotice>().lambda().gt(AlerterNotice::getOffSet, ofst).last(lastSql);
            list = list(queryWrapper);
        } else {
            // 最近一分钟告警信息
            DateTime now = DateTime.now();
            DateTime beforeMinute = DateUtil.offsetMinute(now, -1);
            LambdaQueryWrapper<AlerterNotice> queryWrapper = new QueryWrapper<AlerterNotice>().lambda().ge(AlerterNotice::getCreateTime, DateUtil.format(beforeMinute, DatePattern.NORM_DATETIME_PATTERN)).last(lastSql);
            list = list(queryWrapper);
        }
        if (list != null && !list.isEmpty()) {
            list.forEach(f -> {
                NoticeMessage noticeMessage = new NoticeMessage();
                noticeMessage.setNoticeTime(DateUtil.format(f.getCreateTime(), DatePattern.NORM_DATETIME_PATTERN));
                noticeMessage.setMsgInfo(f.getMsgInfo());
                noticeMessage.setMsgId(f.getId());
                noticeMessage.setTitle(f.getTitle());
                noticeMessage.setNoticeMethod(f.getNoticeMethod());
                result.getMsgList().add(noticeMessage);
            });
            result.setOffSet(String.valueOf(list.get(list.size()-1).getOffSet()));
        } else {
            QueryWrapper<AlerterNotice> offSetQry = new QueryWrapper<AlerterNotice>().select("max(off_set)");
            String maxOffSet = getObj(offSetQry, s -> String.valueOf(s));
            result.setOffSet((StringUtils.isBlank(maxOffSet) ? "0" : maxOffSet));
        }
        return result;
    }
}
