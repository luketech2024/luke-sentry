package com.luke.sentry.storage.handle.query;

import org.apache.commons.lang3.StringUtils;

public class NoneFunc extends QueryFunc {

    public NoneFunc(String field, String alias) {
        super("none", field, alias);
    }

    public NoneFunc(String field) {
        super("none", field);
    }

    @Override
    public String toString() {
        String funcStr = "\""+ field +"\"";
        if (StringUtils.isNotBlank(alias)) {
            funcStr = funcStr + " as \"" + alias + "\"";
        }
        return funcStr;
    }
}
