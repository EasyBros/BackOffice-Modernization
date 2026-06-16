package com.shopmall.common.util;

import java.text.SimpleDateFormat;
import java.util.Date;

public class DateUtil {
    private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyyMMdd");
    private static final java.text.SimpleDateFormat TS = new java.text.SimpleDateFormat("yyyyMMddHHmmss");
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(DateUtil.class);

    public static String today() {
        return SDF.format(new Date());
    }

    public static boolean isExpired(String yyyymmdd) {
        return yyyymmdd.compareTo(today()) < 0;
    }

    public static String nowTs() { return TS.format(java.util.Calendar.getInstance().getTime()); }

    public static String addDays(String yyyymmdd, int n) {
        try {
            java.util.Calendar c = java.util.Calendar.getInstance();
            c.setTime(SDF.parse(yyyymmdd));
            c.add(java.util.Calendar.DAY_OF_MONTH, n);
            return SDF.format(c.getTime());
        } catch (Exception e) { LOG.error("addDays parse failed: " + yyyymmdd, e); return yyyymmdd; }
    }
}
