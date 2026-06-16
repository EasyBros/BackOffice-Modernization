package com.shopmall.dao;

import java.util.Map;

public interface MemberDao {
    Map<String, Object> findById(long id);
    Map<String, Object> findByLoginId(String loginId);
    void deductPoint(Map<String, Object> param);
    void earnPoint(Map<String, Object> param);
    void insert(Map<String, Object> param);

    void recomputeGrade(long memberId);
    java.util.Map<String, Object> findGradeBenefit(long memberId);
    java.util.Map<String, Object> findPointSummary(long memberId);
    java.util.Map<String, Object> findLifetimeSpend(long memberId);
    java.util.Map<String, Object> sumPaidSpend(long memberId);
    java.util.List<java.util.Map<String, Object>> findMembersByGrade(String grade);
    void addPoint(java.util.Map<String, Object> p);
    java.util.List<java.util.Map<String, Object>> findGradeDistribution();
    void earnPointWithCap(java.util.Map<String, Object> p);

    java.util.Map<String, Object> findByLoginIdOrCreate(java.util.Map<String, Object> param);
    int loadAndAwardSignupBonus(long memberId);
}
