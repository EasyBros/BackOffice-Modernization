package com.shopmall.service;

import java.util.List;
import java.util.Map;

public interface SellerService {
    List<Map<String, Object>> getAllSellers();            // UPPERCASE-key rows
    Map<String, Object> getSeller(long sellerId);
    // used by placeOrder commission-weave + settlement: 0 when product has no resolved seller
    int findCommissionByProductId(long productId);
}
