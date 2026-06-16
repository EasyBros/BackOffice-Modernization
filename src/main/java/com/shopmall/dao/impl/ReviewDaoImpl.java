package com.shopmall.dao.impl;

import com.shopmall.dao.ReviewDao;
import com.ibatis.sqlmap.client.SqlMapClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ibatis.support.SqlMapClientDaoSupport;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class ReviewDaoImpl extends SqlMapClientDaoSupport implements ReviewDao {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(ReviewDaoImpl.class);

    @Autowired
    public void init(SqlMapClient sqlMapClient) {
        super.setSqlMapClient(sqlMapClient);
    }

    // selectKey type="post" writes the generated review_id back into the map under "reviewId"
    public void insertReview(Map<String, Object> r) {
        LOG.debug("Review.insertReview r=" + r);
        getSqlMapClientTemplate().insert("Review.insertReview", r);
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> findByProduct(long productId) {
        LOG.debug("Review.findByProduct productId=" + productId);
        return getSqlMapClientTemplate().queryForList("Review.findByProduct", productId);
    }

    // C2: GROUP BY ... HAVING COUNT(*) >= 1 -> null when the product has no reviews (caller surfaces "no reviews")
    @SuppressWarnings("unchecked")
    public Map<String, Object> getRatingSummary(long productId) {
        LOG.debug("Review.getRatingSummary productId=" + productId);
        return (Map<String, Object>) getSqlMapClientTemplate().queryForObject("Review.getRatingSummary", productId);
    }
}
