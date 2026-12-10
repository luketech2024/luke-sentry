package com.luke.sentry.server.entity.request;

import java.io.Serializable;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChangeStateReq implements Serializable {

    @NotNull(message = "id不能为空")
    private Integer id;

    @NotNull(message = "状态不能为空")
    private Integer enableStatus;
}
