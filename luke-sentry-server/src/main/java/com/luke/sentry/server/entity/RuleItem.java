package com.luke.sentry.server.entity;

import java.io.Serializable;
import javax.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * 条件项
 */
@Data
public class RuleItem implements Serializable {

    private String linker;

    /** 字段名 */
    @NotEmpty(message = "字段名不能为空")
    private String fieldName;

    /**
     * 变量名
     */
    private String varName;

    /** 运算符 */
    @NotEmpty(message = "运算符不能为空")
    private String operator;

    /** 条件值 */
    @NotEmpty(message = "条件值不能为空")
    private String conditionVal;
}
