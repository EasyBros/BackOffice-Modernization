package com.shopmall.dao;

import java.util.List;
import java.util.Map;

public interface PgTransactionDao {
    // selectKey post -> tx["pgTxId"]. param: orderId, settlementId, txType, tid, amount, createdAt
    void insertPgTx(Map<String, Object> tx);
    // C2 reconcile -> UPPERCASE keys (ORDER_ID/ORDER_AMOUNT/PG_TID/RECONCILE_STATUS). param: fromYmd, toYmd
    List<Map<String, Object>> reconcileMismatches(Map<String, Object> p);
    List<Map<String, Object>> findPgTx();
}
