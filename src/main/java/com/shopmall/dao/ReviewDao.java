package com.shopmall.dao;

import java.util.List;
import java.util.Map;

public interface ReviewDao {
    // selectKey writes the generated review_id back into the map under "reviewId"
    void insertReview(Map<String, Object> r);
    List<Map<String, Object>> findByProduct(long productId);
    // C2: AVG/COUNT/GROUP BY/HAVING/CASE aggregation; EMPTY (null) when the product has no reviews
    Map<String, Object> getRatingSummary(long productId);
}
