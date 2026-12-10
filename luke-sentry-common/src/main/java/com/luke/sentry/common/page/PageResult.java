package com.luke.sentry.common.page;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 分页结果。序列化字段：page、size、total、records（前端依赖这些字段名）。
 */
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 当前页，从 1 开始 */
    private long page;

    /** 每页条数 */
    private long size;

    /** 总条数 */
    private long total;

    private List<T> records = Collections.emptyList();

    public PageResult() {
    }

    public PageResult(long page, long size) {
        this.page = page;
        this.size = size;
    }

    public PageResult(long page, long size, long total) {
        this.page = page;
        this.size = size;
        this.total = total;
    }

    public long getPage() {
        return page;
    }

    public void setPage(long page) {
        this.page = page;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }

    /** 总页数 */
    public long getPages() {
        return size <= 0 ? 0 : (total + size - 1) / size;
    }

    public List<T> getRecords() {
        return records;
    }

    public void setRecords(List<T> records) {
        this.records = records == null ? Collections.<T>emptyList() : records;
    }
}
