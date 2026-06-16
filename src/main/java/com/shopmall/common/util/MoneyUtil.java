package com.shopmall.common.util;

import java.util.List;

public final class MoneyUtil {
    private MoneyUtil() {}
    public static int clampNonNegative(int v) { return Math.max(0, v); }
    public static int sum(List<Integer> parts) { int t = 0; for (Integer p : parts) t += (p == null ? 0 : p.intValue()); return t; }
    public static int max(int a, int b) { return Math.max(a, b); }
    public static int min(int a, int b) { return Math.min(a, b); }
}
