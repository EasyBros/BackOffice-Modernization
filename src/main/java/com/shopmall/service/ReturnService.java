package com.shopmall.service;

import java.util.List;
import java.util.Map;

public interface ReturnService {
    // request a full return for an order: computes refund, restocks, reverses points, cancels payment,
    // and persists a return_request row. Returns a result Map (returnId/refundAmount/restock/etc.).
    Map<String, Object> requestReturn(Map<String, Object> param);

    List<Map<String, Object>> getReturnHistory(long memberId);
}
