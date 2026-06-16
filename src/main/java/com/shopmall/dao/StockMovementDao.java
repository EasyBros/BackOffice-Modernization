package com.shopmall.dao;

import java.util.List;
import java.util.Map;

public interface StockMovementDao {
    // selectKey post -> mv["movementId"]. param: optionId, qty, movementType, source, createdAt
    void insertMovement(Map<String, Object> mv);
    // console history -> UPPERCASE keys (MOVEMENT_ID/OPTION_ID/QTY/MOVEMENT_TYPE/SOURCE/CREATED_AT)
    List<Map<String, Object>> findMovements();
}
