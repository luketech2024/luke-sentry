package com.luke.sentry.storage.handle.query;

import org.apache.commons.lang3.StringUtils;

public class TopFunc extends QueryFunc {

    private int topNum;

    public TopFunc(String field, String alias, int topNum) {
        super("top", field, alias);
        this.topNum = topNum;
    }

    public TopFunc(String field, int topNum) {
        super("top", field);
        this.topNum = topNum;
    }

    @Override
    public String toString() {
        String funcStr = func.concat("(%s,%d)");
        if (!"*".equals(field) || !(field.startsWith("/") && field.endsWith("/"))) {
            funcStr = String.format(funcStr, "\""+ field +"\"", topNum);
        } else {
            funcStr = String.format(funcStr, field, topNum);
        }
        if (StringUtils.isNotBlank(alias)) {
            funcStr = funcStr + " as \"" + alias + "\"";
        }
        return funcStr;
    }
}
