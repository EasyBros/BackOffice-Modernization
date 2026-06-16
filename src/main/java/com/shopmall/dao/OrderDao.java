package com.shopmall.dao;

import java.util.Map;

public interface OrderDao {
    void insertOrder(Map<String, Object> order);        // useGeneratedKeys -> order_id back into map
    void insertOrderItem(Map<String, Object> item);
    void updateStatus(java.util.Map<String, Object> p);  // admin fulfillment/cancellation -> status 3/4

    java.util.List<java.util.Map<String, Object>> findOrdersByMember(long memberId);
    java.util.List<java.util.Map<String, Object>> findOrdersByDateRange(java.util.Map<String, Object> p);
    java.util.List<java.util.Map<String, Object>> findOrderItemsByOrderId(long orderId);
    java.util.Map<String, Object> findOrderHeader(long orderId);
    int countOrdersByMember(long memberId);
    java.util.List<java.util.Map<String, Object>> findRecentPaidOrders(java.util.Map<String, Object> p);
    java.util.List<java.util.Map<String, Object>> salesDaily(java.util.Map<String, Object> p);
    java.util.List<java.util.Map<String, Object>> salesByCategory(java.util.Map<String, Object> p);
    java.util.List<java.util.Map<String, Object>> salesByGrade();
    java.util.List<java.util.Map<String, Object>> salesByPayMethod();
    java.util.List<java.util.Map<String, Object>> topSpenders(java.util.Map<String, Object> p);
    java.util.List<java.util.Map<String, Object>> monthlyRevenue();
    void insertAudit(java.util.Map<String, Object> a);
    void insertNotification(java.util.Map<String, Object> n);
    // Phase 2 (A): verified-purchase back-reference (param: memberId, productId) -> PAID-purchase count
    int countPaidPurchaseOfProduct(java.util.Map<String, Object> p);
}
