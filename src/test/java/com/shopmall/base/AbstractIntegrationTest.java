package com.shopmall.base;

import com.shopmall.service.OrderService;
import com.shopmall.dao.MemberDao;
import com.shopmall.dao.ProductDao;
import com.shopmall.dao.CouponDao;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = {"classpath:spring/applicationContext.xml"})
@Transactional
public abstract class AbstractIntegrationTest {

    @Autowired protected OrderService orderService;
    @Autowired protected MemberDao memberDao;
    @Autowired protected ProductDao productDao;
    @Autowired protected CouponDao couponDao;

    @SuppressWarnings("unchecked")
    protected Map<String, Object> placeAliceOrder() {
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("memberId", Long.valueOf(1L));
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        Map<String, Object> item = new HashMap<String, Object>();
        item.put("optionId", Long.valueOf(1L));
        item.put("qty", Integer.valueOf(2));
        items.add(item);
        param.put("items", items);
        param.put("couponId", Long.valueOf(1L));
        param.put("usePoint", Integer.valueOf(1000));
        param.put("zipcode", "123456");
        param.put("address", "Seoul Test Address");
        param.put("payMethod", "CARD");
        Object result = orderService.placeOrder(param);
        return (Map<String, Object>) result;
    }
}
