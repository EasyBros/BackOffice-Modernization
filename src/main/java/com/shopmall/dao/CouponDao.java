package com.shopmall.dao;

import java.util.Map;

public interface CouponDao {
    Map<String, Object> findApplicableCoupon(Map<String, Object> param);
    void markUsed(long couponId);

    java.util.List<java.util.Map<String, Object>> findApplicableCouponsForOrder(java.util.Map<String, Object> p);
    int findBestCouponDiscount(java.util.Map<String, Object> p);
    int countUsableCoupons(java.util.Map<String, Object> p);
    java.util.List<java.util.Map<String, Object>> findCouponStats();
    java.util.List<java.util.Map<String, Object>> findExpiringCoupons(java.util.Map<String, Object> p);
}
