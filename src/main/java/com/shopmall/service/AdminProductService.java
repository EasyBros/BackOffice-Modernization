package com.shopmall.service;

import java.util.Map;

public interface AdminProductService {
    // god method: branches on form contents (productId present? options[]? mode==SOLD_OUT?) to
    // create / update / sold-out a product + its options in one call. Returns {productId, saved, mode}.
    Map<String, Object> saveProduct(Map<String, Object> form);
    // SOLD_OUT toggle (flips shared product.status that InventoryBiz gates on, C3)
    Map<String, Object> setProductStatus(long productId, String status);
    // absolute stock set on a single option (writes the SAME row InventoryBiz.reserveStock decrements, C3)
    Map<String, Object> setOptionStock(long optionId, int stockQty);
}
