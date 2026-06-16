package com.shopmall.dao;

import com.shopmall.vo.ProductVO;
import com.shopmall.vo.ProductOptionVO;
import java.util.List;
import java.util.Map;

public interface ProductDao {
    List<ProductVO> findAllOnSale();
    List<ProductVO> search(Map<String, Object> param);
    ProductVO findById(long id);
    List<ProductOptionVO> findOptionsByProductId(long productId);
    Map<String, Object> findOptionById(long optionId);
    void deductStock(Map<String, Object> param);
    void restock(Map<String, Object> param);   // RMA: mirror of deductStock (stock_qty + qty)

    java.util.Map<String, Object> findShippingQuote(java.util.Map<String, Object> p);
    java.util.List<java.util.Map<String, Object>> findLowStockOptions(java.util.Map<String, Object> p);
    List<ProductVO> findProductsPaged(java.util.Map<String, Object> p);
    java.util.List<java.util.Map<String, Object>> findCategorySummary(java.util.Map<String, Object> p);
    java.util.List<java.util.Map<String, Object>> findTopSellers(java.util.Map<String, Object> p);
    java.util.List<java.util.Map<String, Object>> findPriceBand();
    int countOnSale();

    // Phase 3 admin write paths (runtime-only; data.sql seed untouched).
    void insertProduct(Map<String, Object> p);        // selectKey writes productId back into the map
    void updateProduct(Map<String, Object> p);
    void setProductStatus(Map<String, Object> p);     // param: productId, status -> shared product.status (C3)
    void insertProductOption(Map<String, Object> o);  // selectKey writes optionId back into the map
    void updateProductOption(Map<String, Object> o);
    void setOptionStock(Map<String, Object> o);       // param: optionId, stockQty -> shared stock row (C3)
}
