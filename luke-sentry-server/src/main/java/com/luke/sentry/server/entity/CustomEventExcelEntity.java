package com.luke.sentry.server.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

@Data
public class CustomEventExcelEntity {

    @ExcelProperty(value = "事件编码")
    @ColumnWidth(20)
    private String eventType;

    /** 付款方账户 */
    @ExcelProperty(value = "事件描述")
    @ColumnWidth(20)
    private String eventDesc;

    /** 付款方账户名 */
    @ExcelProperty(value = "统计时间")
    @ColumnWidth(12)
    private String date;

    /** 转账金额,单位分 */
    @ExcelProperty(value = "出现次数")
    private String count;

}
