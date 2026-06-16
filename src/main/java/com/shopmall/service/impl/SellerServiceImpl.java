package com.shopmall.service.impl;

import com.shopmall.dao.SellerDao;
import com.shopmall.service.SellerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Read-only marketplace seller service. Promotes the denormalized product.seller_name into a queryable seller
 * domain. findCommissionByProductId is the producer side of the checkout commission-weave (placeOrder calls it
 * per line) AND a settlement helper -- it resolves a product's seller commission rate via a LEFT JOIN (0 when
 * the product has no resolved seller), so it can NEVER drop a product row or change the baseline.
 */
@Service
public class SellerServiceImpl implements SellerService {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(SellerServiceImpl.class);

    @Autowired private SellerDao sellerDao;

    public List<Map<String, Object>> getAllSellers() {
        return sellerDao.findAllSellers();
    }

    public Map<String, Object> getSeller(long sellerId) {
        return sellerDao.findSellerById(sellerId);
    }

    public int findCommissionByProductId(long productId) {
        int rate = sellerDao.findCommissionByProductId(productId);
        LOG.debug("findCommissionByProductId productId=" + productId + " rate=" + rate);
        return rate;
    }
}
