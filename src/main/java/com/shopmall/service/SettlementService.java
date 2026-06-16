package com.shopmall.service;

import java.util.List;
import java.util.Map;

public interface SettlementService {
    // god method: per-seller gross -> commission -> pgFee -> VAT withholding -> net payout, in-tx payout +
    // persist settlement(+lines). ctx IN: fromYmd, toYmd, sellerId(nullable). Returns a result Map (UPPERCASE-
    // free keys: settlementCount, sellerCount, auditCount, settlementIds).
    Map<String, Object> runSettlement(Map<String, Object> ctx);
    List<Map<String, Object>> listSettlements();
    Map<String, Object> getSettlement(long settlementId);
    List<Map<String, Object>> getSettlementLines(long settlementId);
}
