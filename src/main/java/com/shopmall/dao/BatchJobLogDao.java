package com.shopmall.dao;

import java.util.List;
import java.util.Map;

public interface BatchJobLogDao {
    // selectKey post -> log["jobLogId"]. param: jobName, status, startedAt, detail
    void insertJobLog(Map<String, Object> log);
    // console history -> UPPERCASE keys (JOB_LOG_ID/JOB_NAME/STATUS/STARTED_AT/DETAIL)
    List<Map<String, Object>> findJobLogs();
    // optional per-job filter -> param: jobName(nullable)
    List<Map<String, Object>> findJobLogsByName(Map<String, Object> p);
}
