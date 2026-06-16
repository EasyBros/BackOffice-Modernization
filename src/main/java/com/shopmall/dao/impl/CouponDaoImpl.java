package com.shopmall.dao.impl;

import com.shopmall.dao.CouponDao;
import com.ibatis.sqlmap.client.SqlMapClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ibatis.support.SqlMapClientDaoSupport;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
public class CouponDaoImpl extends SqlMapClientDaoSupport implements CouponDao {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(CouponDaoImpl.class);

    @Autowired
    public void init(SqlMapClient sqlMapClient) {
        super.setSqlMapClient(sqlMapClient);
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> findApplicableCoupon(Map<String, Object> param) {
        return (Map<String, Object>) getSqlMapClientTemplate().queryForObject("Coupon.findApplicableCoupon", param);
    }

    public void markUsed(long couponId) {
        getSqlMapClientTemplate().update("Coupon.markUsed", couponId);
    }

    @SuppressWarnings("unchecked")
    public java.util.List<java.util.Map<String, Object>> findApplicableCouponsForOrder(java.util.Map<String, Object> p) {
        LOG.debug("Coupon.findApplicableCouponsForOrder p=" + p);
        return getSqlMapClientTemplate().queryForList("Coupon.findApplicableCouponsForOrder", p);
    }

    public int findBestCouponDiscount(java.util.Map<String, Object> p) {
        LOG.debug("Coupon.findBestCouponDiscount p=" + p);
        return ((Number) getSqlMapClientTemplate().queryForObject("Coupon.findBestCouponDiscount", p)).intValue();
    }

    public int countUsableCoupons(java.util.Map<String, Object> p) {
        LOG.debug("Coupon.countUsableCoupons p=" + p);
        return ((Number) getSqlMapClientTemplate().queryForObject("Coupon.countUsableCoupons", p)).intValue();
    }

    @SuppressWarnings("unchecked")
    public java.util.List<java.util.Map<String, Object>> findCouponStats() {
        LOG.debug("Coupon.findCouponStats");
        return getSqlMapClientTemplate().queryForList("Coupon.findCouponStats");
    }

    @SuppressWarnings("unchecked")
    public java.util.List<java.util.Map<String, Object>> findExpiringCoupons(java.util.Map<String, Object> p) {
        LOG.debug("Coupon.findExpiringCoupons p=" + p);
        return getSqlMapClientTemplate().queryForList("Coupon.findExpiringCoupons", p);
    }
}
