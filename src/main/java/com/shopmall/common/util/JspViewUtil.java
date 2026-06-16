package com.shopmall.common.util;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Static view-helper junk-drawer, called directly from JSP scriptlets
 * (e.g. <%= JspViewUtil.formatKrw(x) %>). INTENTIONAL legacy anti-pattern for
 * the modernization exercise: a grab-bag of static methods, a shared
 * NON-thread-safe SimpleDateFormat, and a THIRD copy of the order-status label
 * decode (the SQL CASE in OrderSqlMap#findOrdersByMember and
 * OrderServiceImpl#statusLabel are the other two). Not a bug — this is exactly
 * the kind of static coupling an agent is meant to discover and modernize.
 */
public final class JspViewUtil {

    private JspViewUtil() {}

    // shared, NON-thread-safe formatter (deliberate static-coupling / concurrency trap)
    private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyyMMdd");

    /** Status label decode — THIRD duplicate (English, identical strings to the SQL CASE and the service). */
    public static String statusLabel(int status) {
        switch (status) {
            case 1:  return "PLACED";
            case 2:  return "PAID";
            case 3:  return "SHIPPED";
            case 4:  return "CANCELLED";
            case 5:  return "RETURNED";
            default: return "UNKNOWN";
        }
    }

    /** Comma-grouped won amount; allocates a new DecimalFormat on every call (period-authentic waste). */
    public static String formatKrw(Object amount) {
        if (amount == null) return "0";
        long v = ((Number) amount).longValue();
        return new DecimalFormat("#,##0").format(v);
    }

    /** Re-sums line amounts in the VIEW, independently of the persisted order total (scattered logic). */
    @SuppressWarnings("rawtypes")
    public static int subtotalOf(List items) {
        int sum = 0;
        if (items == null) return 0;
        for (Object o : items) {
            Map row = (Map) o;
            Object la = row.get("LINE_AMOUNT");
            if (la != null) {
                sum += ((Number) la).intValue();
            } else {
                int qty = row.get("QTY") == null ? 0 : ((Number) row.get("QTY")).intValue();
                int up  = row.get("UNIT_PRICE") == null ? 0 : ((Number) row.get("UNIT_PRICE")).intValue();
                sum += qty * up;
            }
        }
        return sum;
    }

    /** "N days ago" from a yyyyMMdd string using the shared SDF (swallows parse errors -> ""). */
    public static String daysAgo(String yyyymmdd) {
        if (yyyymmdd == null || yyyymmdd.length() < 8) return "";
        try {
            Date d = SDF.parse(yyyymmdd);
            long ms = System.currentTimeMillis() - d.getTime();
            long days = ms / (1000L * 60 * 60 * 24);
            if (days <= 0) return "today";
            return days + " days ago";
        } catch (Exception e) {
            return "";
        }
    }
}
