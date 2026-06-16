package com.shopmall.dao;

import java.util.List;
import java.util.Map;

public interface NotificationLogDao {
    // selectKey post -> log["notificationId"]. param: channel, target, payload, status, retryCnt, createdAt
    void insertLog(Map<String, Object> log);
    // dead-letter sweep source -> UPPERCASE keys (NOTIFICATION_ID/CHANNEL/TARGET/PAYLOAD/STATUS/RETRY_CNT)
    List<Map<String, Object>> findFailed();
    // param: notificationId, status, retryCnt
    void updateStatus(Map<String, Object> p);
    List<Map<String, Object>> findRecentLogs();
}
