package com.luke.sentry.storage.handle.query;

import org.apache.commons.lang3.StringUtils;

public class PercentileFunc extends QueryFunc {

    private int pNum;

    public PercentileFunc(String field, String alias, int pNum) {
        super("percentile", field, alias);
        this.pNum = pNum;
    }

    public PercentileFunc(String field, int pNum) {
        super("percentile", field);
        this.pNum = pNum;
    }

    @Override
    public String toString() {
        String funcStr = func.concat("(%s,%d)");
        if (!"*".equals(field) || !(field.startsWith("/") && field.endsWith("/"))) {
            funcStr = String.format(funcStr, "\""+ field +"\"", pNum);
        } else {
            funcStr = String.format(funcStr, field, pNum);
        }
        if (StringUtils.isNotBlank(alias)) {
            funcStr = funcStr + " as \"" + alias + "\"";
        }
        return funcStr;
    }
}
