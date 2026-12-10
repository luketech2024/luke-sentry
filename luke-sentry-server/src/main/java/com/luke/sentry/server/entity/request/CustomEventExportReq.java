package com.luke.sentry.server.entity.request;

import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.storage.annotation.Query;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
@Data
public class CustomEventExportReq extends CustomEventReq implements Serializable {

    @NotEmpty(message = "事件描述不能为空")
    private String eventDesc;

}
