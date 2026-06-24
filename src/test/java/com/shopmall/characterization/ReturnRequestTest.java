package com.shopmall.characterization;

import com.shopmall.base.AbstractIntegrationTest;
import com.shopmall.service.ReturnService;
import org.springframework.beans.factory.annotation.Autowired;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class ReturnRequestTest extends AbstractIntegrationTest {

    @Autowired private ReturnService returnService;

    @Test
    public void requestReturn_eligible_fullRefund() {
        Map<String, Object> order = placeAliceOrder();
        long orderId = ((Number) order.get("orderId")).longValue();

        Map<String, Object> param = new HashMap<String, Object>();
        param.put("orderId", Long.valueOf(orderId));
        param.put("reason", "changed mind");

        Map<String, Object> result = returnService.requestReturn(param);

        assertNotNull(result);
        assertNull("should not be rejected", result.get("rejected"));
        assertEquals(28500, ((Number) result.get("refundAmount")).intValue());
        assertEquals(Boolean.TRUE, result.get("restockApplied"));
        assertNotNull(result.get("returnId"));

        // stock restored: 98 -> 100
        Map<String, Object> opt = productDao.findOptionById(1L);
        assertEquals(100, ((Number) opt.get("STOCK_QTY")).intValue());
    }

    @Test
    public void requestReturn_alreadyReturned_rejected() {
        Map<String, Object> order = placeAliceOrder();
        long orderId = ((Number) order.get("orderId")).longValue();

        // first return succeeds
        Map<String, Object> param1 = new HashMap<String, Object>();
        param1.put("orderId", Long.valueOf(orderId));
        param1.put("reason", "first return");
        Map<String, Object> first = returnService.requestReturn(param1);
        assertNull("first return should succeed", first.get("rejected"));

        // second return rejected (status=5 RETURNED -> ALREADY_RETURNED by SQL CASE)
        Map<String, Object> param2 = new HashMap<String, Object>();
        param2.put("orderId", Long.valueOf(orderId));
        param2.put("reason", "duplicate attempt");
        Map<String, Object> second = returnService.requestReturn(param2);

        assertNotNull(second);
        assertEquals(Boolean.TRUE, second.get("rejected"));
    }

    @Test
    public void requestReturn_orderNotFound_rejected() {
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("orderId", Long.valueOf(99999L));
        param.put("reason", "nonexistent");

        Map<String, Object> result = returnService.requestReturn(param);

        assertNotNull(result);
        assertEquals(Boolean.TRUE, result.get("rejected"));
        assertEquals("order not found", result.get("reason"));
    }
}
