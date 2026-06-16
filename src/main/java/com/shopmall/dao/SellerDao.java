package com.shopmall.dao;

import java.util.List;
import java.util.Map;

public interface SellerDao {
    // seller roster -> UPPERCASE keys (SELLER_ID/NAME/COMMISSION_RATE/BANK_ACCOUNT/BIZ_REG_NO/CREATED_AT)
    List<Map<String, Object>> findAllSellers();
    Map<String, Object> findSellerById(long sellerId);   // null when unknown
    // commission rate for the product's seller via LEFT JOIN; 0 when the product has no resolved seller
    int findCommissionByProductId(long productId);
}
