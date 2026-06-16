package com.shopmall.common;

public final class Constants {
    private Constants() {}
    public static final int FREE_SHIPPING_MIN = 50000;
    public static final int SHIPPING_FEE = 2500;
    public static final int SHIPPING_FEE_JEJU = 5000;
    public static final int VAT_RATE = 10;            // percent
    public static final int POINT_EARN_RATE_VIP = 5;
    public static final int GRADE_B_RATE = 2;          // percent (B-grade discount/earn tier)
    public static final int GRADE_A_THRESHOLD = 1000000;
    public static final int GRADE_B_THRESHOLD = 300000;
    public static final int MAX_POINT_PER_ORDER = 30000;
    public static final int MAX_USE_POINT_RATIO = 50;  // percent
    public static final int MIN_COUPON_ORDER = 10000;
    public static final int PAGE_SIZE = 20;
    public static final int BUSINESS_OPEN_HOUR = 9;
    public static final int BUSINESS_CLOSE_HOUR = 18;
    public static final long ADMIN_MEMBER_ID = 1L;
    public static final int STATUS_PLACED = 1;
    public static final int STATUS_PAID = 2;
    public static final int STATUS_SHIPPED = 3;
    public static final int STATUS_CANCELLED = 4;
    // RMA: a returned/refunded order. Reachable ONLY via the return flow (ReturnServiceImpl ->
    // OrderDao.updateStatus, which has no 1..4 guard), NEVER via OrderService.updateOrderStatus.
    // This label is intentionally DUPLICATED across JspViewUtil.statusLabel (5th arm),
    // ReturnSqlMap#findReturnsByMember (SQL CASE), and returnForm.jsp scriptlet (C6 scattered label).
    public static final int STATUS_RETURNED = 5;
    public static final int RETURN_WINDOW_DAYS = 7;   // FAQ-advertised 7-day return policy
    public static final String PAY_CARD = "CARD";
    public static final String PAY_BANK = "BANK";
    public static final String PAY_POINT = "POINT";
    public static final String[] CATEGORIES = {"ELECTRONICS","ACCESSORY","HOME","FASHION","SPORTS","BOOKS"};
}
