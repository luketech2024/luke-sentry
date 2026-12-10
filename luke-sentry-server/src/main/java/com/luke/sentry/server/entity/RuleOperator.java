package com.luke.sentry.server.entity;

import java.util.Arrays;

public enum RuleOperator {
    EQ("==", "等于") {
        @Override
        public String parse(String key, Object val) {
            String strVal = String.valueOf(val);
            return String.format("@.%s %s %s", key, EQ.code, strVal);
        }
    },
    NE( "!=", "不等于") {
        @Override
        public String parse(String key, Object val) {
            String strVal = String.valueOf(val);
            return String.format("@.%s %s %s", key, NE.code, strVal);
        }
    },
    GT(">", "大于") {
        @Override
        public String parse(String key, Object val) {
            return String.format("@.%s %s %s", key, GT.code, val);
        }
    },
    GE(">=", "大于等于") {
        @Override
        public String parse(String key, Object val) {
            return String.format("@.%s %s %s", key, GE.code, val);
        }
    },
    LT("<", "小于"){
        @Override
        public String parse(String key, Object val) {
            return String.format("@.%s %s %s", key, LT.code, val);
        }
    },
    LE("<=", "小于等于"){
        @Override
        public String parse(String key, Object val) {
            return String.format("@.%s %s %s", key, LE.code, val);
        }
    },
    IN("in", "匹配任意一项"){
        @Override
        public String parse(String key, Object val) {
            return String.format("@.%s %s %s", key, IN.code, "[" + val + "]");
        }
    },
    NOT_IN("nin", "不匹配任意一项") {
        @Override
        public String parse(String key, Object val) {
            return String.format("@.%s %s %s", key, NOT_IN.code, "[" + val + "]");
        }
    },
    REG_EXP("=~", "正则表达式") {
        @Override
        public String parse(String key, Object val) {
            return String.format("@.%s %s %s", key, REG_EXP.code,  val);
        }
    }
   ;

    private String code;

    private String describe;

    public static RuleOperator getByCode(String code) {
        return Arrays.stream(RuleOperator.values()).filter(f -> f.code.equals(code)).findFirst().orElse(null);
    }

    public String getCode() {
        return this.code;
    }

    public String getDescribe() {
        return this.describe;
    }

    RuleOperator(String code, String describe) {
        this.code = code;
        this.describe = describe;
    }

    public abstract String parse(String key, Object val);
}
