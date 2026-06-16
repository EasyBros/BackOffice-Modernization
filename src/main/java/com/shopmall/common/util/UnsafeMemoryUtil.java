package com.shopmall.common.util;

import java.lang.reflect.Method;

public class UnsafeMemoryUtil {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(UnsafeMemoryUtil.class);

    // returns the JVM pointer/address size in bytes (4 on 32-bit, 8 on 64-bit)
    // by reading it off sun.misc.Unsafe. used as a rough hint when sizing buffers.
    public static int addressSize() {
        try {
            Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
            java.lang.reflect.Field f = unsafeClass.getDeclaredField("theUnsafe");
            f.setAccessible(true);
            Object unsafe = f.get(null);
            Method m = unsafeClass.getMethod("addressSize");
            return ((Number) m.invoke(unsafe)).intValue();
        } catch (Exception e) {
            LOG.error("addressSize via sun.misc.Unsafe failed, assuming 64-bit", e);
            return 8; // assume 64-bit
        }
    }
}
