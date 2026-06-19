package com.shopmall.characterization;

import com.shopmall.base.AbstractIntegrationTest;
import com.shopmall.service.ReturnService;
import org.springframework.beans.factory.annotation.Autowired;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class ReturnCycleTest extends AbstractIntegrationTest {

    @Autowired private ReturnService returnService;

    @Test
    public void processReturn_onSaleProduct_restockApplied() {
        Map<String, Object> order = placeAliceOrder();
        long orderId = ((Number) order.get("orderId")).longValue();

        // verify stock deducted
        Map<String, Object> optBefore = productDao.findOptionById(1L);
        assertEquals(98, ((Number) optBefore.get("STOCK_QTY")).intValue());

        // return
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("orderId", Long.valueOf(orderId));
        param.put("reason", "test restock");
        Map<String, Object> result = returnService.requestReturn(param);

        assertEquals(Boolean.TRUE, result.get("restockApplied"));
        Map<String, Object> optAfter = productDao.findOptionById(1L);
        assertEquals(100, ((Number) optAfter.get("STOCK_QTY")).intValue());
    }

    @SuppressWarnings("unchecked")
    @Test
    public void processReturn_soldOutProduct_noRestock() {
        // place order with SOLD_OUT product (option 21, product 4)
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("memberId", Long.valueOf(1L));
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        Map<String, Object> item = new HashMap<String, Object>();
        item.put("optionId", Long.valueOf(21L));
        item.put("qty", Integer.valueOf(1));
        items.add(item);
        param.put("items", items);
        param.put("zipcode", "123456");
        param.put("address", "Seoul");
        param.put("payMethod", "CARD");

        Map<String, Object> order = (Map<String, Object>) orderService.placeOrder(param);
        assertNotNull(order);
        long orderId = ((Number) order.get("orderId")).longValue();

        // stock NOT deducted (SOLD_OUT skipped)
        Map<String, Object> optBefore = productDao.findOptionById(21L);
        assertEquals(5, ((Number) optBefore.get("STOCK_QTY")).intValue());

        // return
        Map<String, Object> retParam = new HashMap<String, Object>();
        retParam.put("orderId", Long.valueOf(orderId));
        retParam.put("reason", "test no restock");
        Map<String, Object> result = returnService.requestReturn(retParam);

        assertNull("should not be rejected", result.get("rejected"));
        assertEquals(Boolean.FALSE, result.get("restockApplied"));

        // stock unchanged
        Map<String, Object> optAfter = productDao.findOptionById(21L);
        assertEquals(5, ((Number) optAfter.get("STOCK_QTY")).intValue());
    }
}
