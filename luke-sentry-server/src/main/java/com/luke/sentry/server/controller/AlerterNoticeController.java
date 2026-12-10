package com.luke.sentry.server.controller;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.luke.sentry.common.page.PageResult;
import com.luke.sentry.server.annotation.ApiController;
import com.luke.sentry.server.annotation.ApiRequest;
import com.luke.sentry.server.entity.NoticeMessage;
import com.luke.sentry.server.entity.RealTimeMessage;
import com.luke.sentry.server.entity.request.NoticeQueryReq;
import com.luke.sentry.server.service.common.AlerterNoticeService;
import com.luke.sentry.server.service.common.UserContext;
import com.luke.sentry.storage.entity.AlerterNotice;
import com.luke.sentry.storage.entity.User;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@ApiController(urlPath = "/api/notice", note = "通知接口")
public class AlerterNoticeController {

    @Autowired
    private AlerterNoticeService noticeService;

    @ApiRequest(value = "/altMsg", note = "告警信息")
    public PageResult<NoticeMessage> queryList(NoticeQueryReq req) {
        List<NoticeMessage> result = new ArrayList<>();
        User user = UserContext.get();
        Page<AlerterNotice> page = noticeService.isRead(req.getReadFlag(), user.getId(), req.getPage(), req.getPageSize());
        PageResult<NoticeMessage> bfPage = new PageResult<>();
        bfPage.setPage(page.getCurrent());
        bfPage.setSize(page.getSize());
        bfPage.setTotal(page.getTotal());
        page.getRecords().forEach(f -> {
            NoticeMessage noticeMessage = new NoticeMessage();
            noticeMessage.setNoticeTime(DateUtil.format(f.getCreateTime(), DatePattern.NORM_DATETIME_PATTERN));
            noticeMessage.setMsgInfo(f.getMsgInfo());
            noticeMessage.setMsgId(f.getId());
            noticeMessage.setTitle(f.getTitle());
            noticeMessage.setNoticeMethod(f.getNoticeMethod());
            result.add(noticeMessage);
        });
        bfPage.setRecords(result);
        return bfPage;
    }

    @ApiRequest(value = "/isRead", note = "消息已读")
    public boolean read(String msgId) {
        return noticeService.read(UserContext.get().getId(), msgId);
    }

    @ApiRequest(value = "/realTime", note = "实时消息")
    public RealTimeMessage realTime(String offSet) {
        return noticeService.readRealTime(UserContext.get().getId(), offSet);
    }
}
