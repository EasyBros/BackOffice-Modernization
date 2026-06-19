package com.shopmall.characterization;

import com.shopmall.base.AbstractIntegrationTest;
import com.shopmall.common.util.DateUtil;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class CouponCycleTest extends AbstractIntegrationTest {

    @Test
    public void applyCoupon_rateCoupon_discounts3000() {
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("memberId", Long.valueOf(1L));
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        Map<String, Object> item = new HashMap<String, Object>();
        item.put("optionId", Long.valueOf(1L));
        item.put("qty", Integer.valueOf(2));
        items.add(item);
        param.put("items", items);
        param.put("couponId", Long.valueOf(1L));
        param.put("zipcode", "123456");
        param.put("address", "Seoul");
        param.put("payMethod", "CARD");

        @SuppressWarnings("unchecked")
        Map<String, Object> order = (Map<String, Object>) orderService.placeOrder(param);

        // totalPrice=30000, discount=3000, usePoint=0, gradeDiscount: couponId!=null -> 0
        // payAmount=27000, shipping=2500, amountDue=29500
        assertNotNull(order);
        assertEquals(29500, ((Number) order.get("amountDue")).intValue());

        // coupon marked used
        Map<String, Object> cp = new HashMap<String, Object>();
        cp.put("couponId", Long.valueOf(1L));
        cp.put("orderAmount", Integer.valueOf(30000));
        cp.put("today", DateUtil.today());
        assertNull("coupon should be used", couponDao.findApplicableCoupon(cp));
    }

    @Test
    public void applyCoupon_expiredCoupon_discountsZero() {
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("memberId", Long.valueOf(1L));
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        Map<String, Object> item = new HashMap<String, Object>();
        item.put("optionId", Long.valueOf(1L));
        item.put("qty", Integer.valueOf(2));
        items.add(item);
        param.put("items", items);
        param.put("couponId", Long.valueOf(3L)); // EXPIRED, expire=20200101
        param.put("zipcode", "123456");
        param.put("address", "Seoul");
        param.put("payMethod", "CARD");

        @SuppressWarnings("unchecked")
        Map<String, Object> order = (Map<String, Object>) orderService.placeOrder(param);

        // discount=0 (expired coupon not found by SQL), couponId!=null -> gradeDiscount=0
        // payAmount=30000, shipping=2500, amountDue=32500
        assertNotNull(order);
        assertEquals(32500, ((Number) order.get("amountDue")).intValue());

        // expired coupon NOT marked used (query found nothing -> markUsed never called)
        Map<String, Object> cp = new HashMap<String, Object>();
        cp.put("couponId", Long.valueOf(3L));
        cp.put("orderAmount", Integer.valueOf(30000));
        cp.put("today", "20190101"); // date before expiry to verify coupon still exists unused
        Map<String, Object> coupon = couponDao.findApplicableCoupon(cp);
        assertNotNull("expired coupon should not be marked used", coupon);
    }

    @Test
    public void applyCoupon_soldOutProduct_discountsZero() {
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("memberId", Long.valueOf(1L));
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        Map<String, Object> item = new HashMap<String, Object>();
        item.put("optionId", Long.valueOf(21L)); // Refurbished, product_id=4, SOLD_OUT, stock=5
        item.put("qty", Integer.valueOf(1));
        items.add(item);
        param.put("items", items);
        param.put("couponId", Long.valueOf(1L)); // WELCOME10
        param.put("zipcode", "123456");
        param.put("address", "Seoul");
        param.put("payMethod", "CARD");

        @SuppressWarnings("unchecked")
        Map<String, Object> order = (Map<String, Object>) orderService.placeOrder(param);

        // promoStockEligible=false -> discount=0, coupon NOT used
        // base_price=120000, extra=0, totalPrice=120000
        // payAmount=120000, shipping: 120000>=50000 -> FREE, amountDue=120000
        assertNotNull(order);
        assertEquals(120000, ((Number) order.get("amountDue")).intValue());

        // stock NOT deducted (SOLD_OUT product skipped by reserveStock)
        Map<String, Object> opt = productDao.findOptionById(21L);
        assertEquals(5, ((Number) opt.get("STOCK_QTY")).intValue());

        // coupon NOT marked used
        Map<String, Object> cp = new HashMap<String, Object>();
        cp.put("couponId", Long.valueOf(1L));
        cp.put("orderAmount", Integer.valueOf(120000));
        cp.put("today", DateUtil.today());
        assertNotNull("coupon should NOT be used", couponDao.findApplicableCoupon(cp));
    }
}
