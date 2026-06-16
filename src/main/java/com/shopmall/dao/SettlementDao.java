package com.shopmall.dao;

import java.util.List;
import java.util.Map;

public interface SettlementDao {
    // C2 per-seller gross aggregation -> UPPERCASE keys (SELLER_ID/SELLER_NAME/COMMISSION_RATE/UNITS/GROSS)
    // param: fromYmd, toYmd, minGross, sellerId(nullable)
    List<Map<String, Object>> grossBySeller(Map<String, Object> p);
    // producer->consumer proof: how many COMMISSION AUDIT rows the checkout side persisted in the period
    // param: fromYmd, toYmd -> UPPERCASE key AUDIT_COUNT
    Map<String, Object> commissionAuditCount(Map<String, Object> p);

    void insertSettlement(Map<String, Object> header);   // selectKey -> header["settlementId"]
    void insertSettlementLine(Map<String, Object> line);
    List<Map<String, Object>> findSettlements();
    Map<String, Object> findSettlementById(long settlementId);
    List<Map<String, Object>> findSettlementLines(long settlementId);
    void updateSettlementStatus(Map<String, Object> p);  // param: settlementId, status, payoutTid
}
