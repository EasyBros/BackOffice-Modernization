package com.shopmall.characterization;

import com.shopmall.base.AbstractIntegrationTest;
import com.shopmall.common.util.DateUtil;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class OrderPlaceTest extends AbstractIntegrationTest {

    @Test
    public void placeOrder_alice_withCouponAndPoint() {
        Map<String, Object> order = placeAliceOrder();

        assertNotNull(order);
        assertEquals(28500, ((Number) order.get("amountDue")).intValue());
        assertEquals(2500, ((Number) order.get("shippingFee")).intValue());
        assertEquals(2728, ((Number) order.get("vat")).intValue());

        // stock: 100 -> 98
        Map<String, Object> opt = productDao.findOptionById(1L);
        assertEquals(98, ((Number) opt.get("STOCK_QTY")).intValue());

        // member point: 10000 - 1000 + 1560 = 10560
        Map<String, Object> member = memberDao.findById(1L);
        assertEquals(10560, ((Number) member.get("POINT")).intValue());

        // coupon marked used (findApplicableCoupon returns null for used coupons)
        Map<String, Object> cp = new HashMap<String, Object>();
        cp.put("couponId", Long.valueOf(1L));
        cp.put("orderAmount", Integer.valueOf(30000));
        cp.put("today", DateUtil.today());
        Map<String, Object> coupon = couponDao.findApplicableCoupon(cp);
        assertNull("coupon should be marked used", coupon);
    }

    @Test
    public void placeOrder_insufficientStock_returnsNegative() {
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("memberId", Long.valueOf(1L));
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        Map<String, Object> item = new HashMap<String, Object>();
        item.put("optionId", Long.valueOf(3L)); // Blue Switch, stock=0
        item.put("qty", Integer.valueOf(1));
        items.add(item);
        param.put("items", items);
        param.put("zipcode", "123456");
        param.put("address", "Seoul");
        param.put("payMethod", "CARD");

        Object result = orderService.placeOrder(param);

        assertTrue(result instanceof Long);
        assertEquals(-1L, ((Long) result).longValue());
    }

    @Test
    public void placeOrder_invalidOption_returnsNegative() {
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("memberId", Long.valueOf(1L));
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        Map<String, Object> item = new HashMap<String, Object>();
        item.put("optionId", Long.valueOf(99999L));
        item.put("qty", Integer.valueOf(1));
        items.add(item);
        param.put("items", items);
        param.put("zipcode", "123456");
        param.put("address", "Seoul");
        param.put("payMethod", "CARD");

        Object result = orderService.placeOrder(param);

        assertTrue(result instanceof Long);
        assertEquals(-1L, ((Long) result).longValue());
    }
}
