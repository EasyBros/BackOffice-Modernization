package com.shopmall.service;

import java.util.List;
import java.util.Map;

public interface ReviewService {
    List<Map<String, Object>> getReviews(long productId);
    // C2 SQL aggregate; empty Map when the product has no reviews (caller renders "no reviews yet")
    Map<String, Object> getRatingSummary(long productId);
    // verified-purchase-gated write; param: productId, memberId, rating, title, body
    Map<String, Object> writeReview(Map<String, Object> param);
}
