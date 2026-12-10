package com.luke.sentry.sdk.utils;

import java.io.PrintWriter;

public class ExceptionUtil {

    /**
     * 异常转String
     * @param e
     * @return
     */
    public static String toString(Throwable e) {
        UnsafeStringWriter w = new UnsafeStringWriter();
        PrintWriter p = new PrintWriter(w);
        p.print(e.getClass().getName());
        if (e.getMessage() != null) {
            p.print(": " + e.getMessage());
        }
        p.println();
        try {
            e.printStackTrace(p);
            return w.toString();
        } finally {
            p.close();
        }
    }

    public static String toString(String msg, Throwable e) {
        UnsafeStringWriter w = new UnsafeStringWriter();
        w.write(msg + "\n");
        PrintWriter p = new PrintWriter(w);
        try {
            e.printStackTrace(p);
            return w.toString();
        } finally {
            p.close();
        }
    }

    public static String getErrorMsg(String failureReason) {
        String errorMsg = null;
        if (failureReason != null && failureReason.length() > 2) {
            try {
                int startIdx = failureReason.indexOf(":");
                int endIdx = failureReason.indexOf("\n");
                if (endIdx < 0) endIdx = failureReason.length();
                errorMsg = failureReason.substring(startIdx + 1, endIdx).trim();
            } catch (Exception e) {}
        }
        return errorMsg;
    }
}
