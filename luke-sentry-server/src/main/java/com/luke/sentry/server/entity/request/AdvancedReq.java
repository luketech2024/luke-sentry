package com.luke.sentry.server.entity.request;

import java.io.Serializable;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdvancedReq  implements Serializable {

    /**
     * 查询类型
     */
    @NotNull(message = "搜索类型不能为空")
    private AdvancedType searchByType;

    /**
     * 查询条件
     */
    public String condition;
}
