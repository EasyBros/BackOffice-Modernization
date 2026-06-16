package com.shopmall.dao.impl;

import com.shopmall.dao.MemberDao;
import com.ibatis.sqlmap.client.SqlMapClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ibatis.support.SqlMapClientDaoSupport;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
public class MemberDaoImpl extends SqlMapClientDaoSupport implements MemberDao {

    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(MemberDaoImpl.class);

    // upward back-edge: the Repository reaches into the Biz layer (worst-case layering violation).
    // required=false so Spring 3.2 field injection does not fail eager circular-init at context startup.
    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private com.shopmall.biz.OrderBiz orderBiz;

    @Autowired
    public void init(SqlMapClient sqlMapClient) {
        super.setSqlMapClient(sqlMapClient);
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> findById(long id) {
        return (Map<String, Object>) getSqlMapClientTemplate().queryForObject("Member.findById", id);
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> findByLoginId(String loginId) {
        return (Map<String, Object>) getSqlMapClientTemplate().queryForObject("Member.findByLoginId", loginId);
    }

    public void deductPoint(Map<String, Object> param) {
        getSqlMapClientTemplate().update("Member.deductPoint", param);
    }

    public void earnPoint(Map<String, Object> param) {
        getSqlMapClientTemplate().update("Member.earnPoint", param);
    }

    // selectKey type="post" writes the generated member_id back into the map under "memberId"
    public void insert(Map<String, Object> param) {
        getSqlMapClientTemplate().insert("Member.insert", param);
    }

    public void recomputeGrade(long memberId) {
        LOG.debug("Member.recomputeGrade memberId={}", memberId);
        getSqlMapClientTemplate().update("Member.recomputeGrade", memberId);
    }

    @SuppressWarnings("unchecked")
    public java.util.Map<String, Object> findGradeBenefit(long memberId) {
        LOG.debug("Member.findGradeBenefit memberId={}", memberId);
        return (java.util.Map<String, Object>) getSqlMapClientTemplate().queryForObject("Member.findGradeBenefit", memberId);
    }

    @SuppressWarnings("unchecked")
    public java.util.Map<String, Object> findPointSummary(long memberId) {
        LOG.debug("Member.findPointSummary memberId={}", memberId);
        return (java.util.Map<String, Object>) getSqlMapClientTemplate().queryForObject("Member.findPointSummary", memberId);
    }

    @SuppressWarnings("unchecked")
    public java.util.Map<String, Object> findLifetimeSpend(long memberId) {
        LOG.debug("Member.findLifetimeSpend memberId={}", memberId);
        return (java.util.Map<String, Object>) getSqlMapClientTemplate().queryForObject("Member.findLifetimeSpend", memberId);
    }

    @SuppressWarnings("unchecked")
    public java.util.Map<String, Object> sumPaidSpend(long memberId) {
        LOG.debug("Member.sumPaidSpend memberId={}", memberId);
        return (java.util.Map<String, Object>) getSqlMapClientTemplate().queryForObject("Member.sumPaidSpend", memberId);
    }

    @SuppressWarnings("unchecked")
    public java.util.List<java.util.Map<String, Object>> findMembersByGrade(String grade) {
        LOG.debug("Member.findMembersByGrade grade={}", grade);
        return getSqlMapClientTemplate().queryForList("Member.findMembersByGrade", grade);
    }

    public void addPoint(java.util.Map<String, Object> p) {
        LOG.debug("Member.addPoint p={}", p);
        getSqlMapClientTemplate().update("Member.addPoint", p);
    }

    @SuppressWarnings("unchecked")
    public java.util.List<java.util.Map<String, Object>> findGradeDistribution() {
        LOG.debug("Member.findGradeDistribution");
        return getSqlMapClientTemplate().queryForList("Member.findGradeDistribution");
    }

    public void earnPointWithCap(java.util.Map<String, Object> p) {
        LOG.debug("Member.earnPointWithCap p={}", p);
        getSqlMapClientTemplate().update("Member.earnPointWithCap", p);
    }

    // create-if-absent orchestration that belongs in a Service layer, done here in the DAO.
    @SuppressWarnings("unchecked")
    public java.util.Map<String, Object> findByLoginIdOrCreate(java.util.Map<String, Object> param) {
        String loginId = param.get("loginId") == null ? null : String.valueOf(param.get("loginId"));
        LOG.debug("Member.findByLoginIdOrCreate loginId={}", loginId);
        Map<String, Object> existing = findByLoginId(loginId);
        if (existing == null) {
            this.insert(param);
        }
        return findByLoginId(loginId);
    }

    // welcome bonus granted once on signup (in points)
    private static final int SIGNUP_BONUS = 1000;

    // DAO reaching UP into the Biz layer to drive point accrual — egregious upward dependency.
    // Awards a genuine, PERSISTED welcome bonus: the new member's point goes from 0 to 1000.
    // Still drives the upward DAO->Biz edge (orderBiz.earnPoint) as a side hook, but the
    // balance change that actually persists is the addPoint write below — so removing this
    // method (or its persisted write) changes member.point in the DB.
    public int loadAndAwardSignupBonus(long memberId) {
        Map<String, Object> m = findById(memberId);
        if (m != null) {
            // upward DAO->Biz edge: still exercised on the reachable signup path
            if (orderBiz != null) {
                try {
                    Map<String, Object> ctx = new java.util.HashMap<String, Object>();
                    ctx.put("memberId", Long.valueOf(memberId));
                    ctx.put("payAmount", Integer.valueOf(0));
                    orderBiz.earnPoint(ctx);
                } catch (Exception e) {
                    LOG.warn("Member.loadAndAwardSignupBonus orderBiz hook failed memberId={}", memberId, e);
                }
            }
            // real, persisted welcome bonus via the existing addPoint statement
            Map<String, Object> bonus = new java.util.HashMap<String, Object>();
            bonus.put("memberId", Long.valueOf(memberId));
            bonus.put("delta", Integer.valueOf(SIGNUP_BONUS));
            addPoint(bonus);
            LOG.debug("Member.loadAndAwardSignupBonus awarded {} points to memberId={}", SIGNUP_BONUS, memberId);
        }
        // return the updated balance (re-read so the caller sees the post-bonus point)
        Map<String, Object> after = findById(memberId);
        return (after != null && after.get("POINT") != null) ? ((Number) after.get("POINT")).intValue() : 0;
    }
}
