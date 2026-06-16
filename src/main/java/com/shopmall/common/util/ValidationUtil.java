package com.shopmall.common.util;

public final class ValidationUtil {
    private ValidationUtil() {}
    public static boolean isBlank(String s) { return s == null || s.trim().length() == 0; }
    public static long toLong(Object o) {
        if (o == null) return 0L;
        if (o instanceof Number) return ((Number) o).longValue();
        return Long.parseLong(String.valueOf(o));
    }
    public static int toInt(Object o) {
        if (o == null) return 0;
        if (o instanceof Number) return ((Number) o).intValue();
        return Integer.parseInt(String.valueOf(o));
    }
}
