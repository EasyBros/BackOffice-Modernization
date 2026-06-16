package com.shopmall.service.impl;

import com.shopmall.biz.ReviewBiz;
import com.shopmall.dao.ReviewDao;
import com.shopmall.service.ReviewService;
import com.shopmall.common.util.DateUtil;
import com.shopmall.common.util.ValidationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Review service. writeReview is gated by ReviewBiz.assertVerifiedPurchase (a real cross-domain back-ref
 * into the Order domain): a non-purchaser is REFUSED with reason "verified purchase required" (load-bearing
 * C3/C4) and NOTHING is persisted. The rating-summary aggregation lives in SQL (C2). All effects are
 * on-demand (no seed rows) -> the POST /orders baseline is untouched. service.impl.*ServiceImpl -> REQUIRED tx.
 */
@Service
public class ReviewServiceImpl implements ReviewService {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(ReviewServiceImpl.class);

    @Autowired private ReviewDao reviewDao;
    @Autowired private ReviewBiz reviewBiz;

    public List<Map<String, Object>> getReviews(long productId) {
        return reviewDao.findByProduct(productId);
    }

    public Map<String, Object> getRatingSummary(long productId) {
        Map<String, Object> summary = reviewDao.getRatingSummary(productId);
        // HAVING COUNT(*) >= 1 -> null for a product with no reviews; normalize to empty Map for the JSON/JSP.
        return summary == null ? new HashMap<String, Object>() : summary;
    }

    public Map<String, Object> writeReview(Map<String, Object> param) {
        LOG.debug("writeReview param=" + param);
        long productId = ValidationUtil.toLong(param.get("productId"));
        long memberId = ValidationUtil.toLong(param.get("memberId"));
        int rating = ValidationUtil.toInt(param.get("rating"));
        String title = param.get("title") == null ? "" : String.valueOf(param.get("title"));
        String body = param.get("body") == null ? "" : String.valueOf(param.get("body"));

        Map<String, Object> result = new HashMap<String, Object>();

        // input validation (rating 1..5, non-blank body)
        if (rating < 1 || rating > 5) {
            result.put("written", Boolean.FALSE);
            result.put("reason", "rating must be 1..5");
            return result;
        }
        if (ValidationUtil.isBlank(body)) {
            result.put("written", Boolean.FALSE);
            result.put("reason", "review body required");
            return result;
        }

        // C3/C4 verified-purchase GATE: refuse non-purchasers (no order exists -> always refused pre-POST /orders).
        boolean verified = reviewBiz.assertVerifiedPurchase(memberId, productId);
        if (!verified) {
            LOG.warn("review refused memberId=" + memberId + " productId=" + productId + " (verified purchase required)");
            result.put("written", Boolean.FALSE);
            result.put("reason", "verified purchase required");
            return result;
        }

        // persist the review (verified_yn snapshot 'Y'; 'Y'/'N' is the C6 magic value)
        Map<String, Object> row = new HashMap<String, Object>();
        row.put("productId", Long.valueOf(productId));
        row.put("memberId", Long.valueOf(memberId));
        row.put("rating", Integer.valueOf(rating));
        row.put("title", title);
        row.put("body", body);
        row.put("verifiedYn", "Y");
        row.put("createdAt", DateUtil.today());
        reviewDao.insertReview(row);

        result.put("written", Boolean.TRUE);
        result.put("reviewId", row.get("reviewId"));
        result.put("verified", Boolean.TRUE);
        LOG.info("writeReview done productId=" + productId + " memberId=" + memberId
                + " reviewId=" + row.get("reviewId"));
        return result;
    }
}
