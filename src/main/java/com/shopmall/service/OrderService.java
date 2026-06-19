package com.shopmall.service;

import java.util.Map;

public interface OrderService {
    // returns the order on success, or -1 when an item is out of stock
    Object placeOrder(Map<String, Object> param);

    java.util.Map<String, Object> loadMemberSnapshot(long memberId);
    java.util.List<java.util.Map<String, Object>> getOrderHistory(long memberId);
    java.util.Map<String, Object> getOrderDetail(long orderId);
    java.util.List<java.util.Map<String, Object>> getCouponOptions(int orderAmount);

    // admin fulfillment/cancellation: writes status 3 (SHIPPED) / 4 (CANCELLED); returns the updated header
    java.util.Map<String, Object> updateOrderStatus(long orderId, int status);

    int countOrdersByMember(long memberId);
    java.util.List<java.util.Map<String, Object>> findOrdersByDateRange(java.util.Map<String, Object> params);
}
