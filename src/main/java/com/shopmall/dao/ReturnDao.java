package com.shopmall.dao;

import java.util.List;
import java.util.Map;

public interface ReturnDao {
    // refund-input header (includes pg_tid/approval_no that Order.findOrderHeader omits)
    Map<String, Object> findOrderForRefund(long orderId);
    // C2: SQL-embedded eligibility/restock decision (param: orderId, windowStart)
    Map<String, Object> checkEligibility(Map<String, Object> p);
    // selectKey writes generated return_id back into the map under "returnId"
    void insertReturn(Map<String, Object> r);
    List<Map<String, Object>> findReturnsByMember(long memberId);
}
