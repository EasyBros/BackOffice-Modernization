package com.shopmall.biz;

import com.shopmall.dao.OrderDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

/**
 * Review business component. The verified-purchase GATE is a genuine cross-domain back-reference (C3/C4):
 * a member may review a product only if they have a PAID (status=2) order containing it. This reads BACK
 * through OrderDao.countPaidPurchaseOfProduct (the count + status=2 gate live in SQL, C2). Deleting this
 * edge makes every write pass -> the gate is neutered, so it is load-bearing. data.sql seeds no orders, so
 * the gate refuses every write until a runtime POST /orders creates a PAID order -> baseline untouched.
 */
@Component
public class ReviewBiz {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(ReviewBiz.class);

    @Autowired private OrderDao orderDao;   // Biz -> DAO back-reference into the Order domain (C3)

    // returns true iff the member has at least one PAID order containing the product.
    public boolean assertVerifiedPurchase(long memberId, long productId) {
        Map<String, Object> p = new HashMap<String, Object>();
        p.put("memberId", Long.valueOf(memberId));
        p.put("productId", Long.valueOf(productId));
        int paid = orderDao.countPaidPurchaseOfProduct(p);
        boolean verified = paid > 0;
        LOG.debug("assertVerifiedPurchase memberId=" + memberId + " productId=" + productId
                + " paidCount=" + paid + " verified=" + verified);
        return verified;
    }
}
