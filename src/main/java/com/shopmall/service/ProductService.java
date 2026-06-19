package com.shopmall.service;

import com.shopmall.vo.ProductVO;
import java.util.List;
import java.util.Map;

public interface ProductService {
    List<ProductVO> getOnSaleProducts();
    List<ProductVO> searchProducts(Map<String, Object> cond);
    Map<String, Object> getProductDetail(long productId);

    ProductVO getProduct(long id);
    List<Map<String, Object>> getCategorySummary();
    List<Map<String, Object>> getTopSellers(int n);
    List<Map<String, Object>> getLowStock(int threshold);
    List<ProductVO> getProductsPaged(int page, int size);
    Map<String, Object> findOptionById(long optionId);
    int countOnSale();
}
