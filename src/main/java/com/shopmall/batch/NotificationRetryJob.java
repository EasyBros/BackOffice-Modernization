package com.shopmall.batch;

import com.shopmall.dao.BatchJobLogDao;
import com.shopmall.dao.NotificationLogDao;
import com.shopmall.common.util.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Nightly notification retry / dead-letter sweep (cron 03:50). Reads notification_log status='FAILED' rows and
 * re-sends each through the dispatch hub (redispatch), transitioning FAILED -> SENT or, at the retry cap, -> DEAD
 * (dead-letter). Real status transitions (load-bearing). ON FRESH BOOT THIS NEVER RUNS (cron 03:50) and the
 * ledger is empty anyway. Logged to batch_job_log.
 */
@Component
public class NotificationRetryJob {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(NotificationRetryJob.class);
    private static final String JOB_NAME = "NOTIFICATION_RETRY";   // C6 magic job key

    @Autowired private NotificationLogDao notificationLogDao;
    @Autowired private NotificationDispatcher dispatcher;
    @Autowired private BatchJobLogDao batchJobLogDao;

    public Map<String, Object> run() {
        LOG.info(JOB_NAME + " start");
        int retried = 0, sent = 0, dead = 0;
        String status = "OK";
        try {
            List<Map<String, Object>> failed = notificationLogDao.findFailed();   // UPPERCASE NOTIFICATION_ID...
            if (failed != null) {
                for (Map<String, Object> row : failed) {
                    String s = dispatcher.redispatch(row);   // FAILED -> SENT / DEAD
                    retried++;
                    if ("SENT".equals(s)) sent++;
                    else if ("DEAD".equals(s)) dead++;
                }
            }
        } catch (Exception e) {
            LOG.error(JOB_NAME + " failed", e);
            status = "ERR";
        }
        Map<String, Object> result = log(status, "retried=" + retried + " sent=" + sent + " dead=" + dead);
        LOG.info(JOB_NAME + " done retried=" + retried + " sent=" + sent + " dead=" + dead + " status=" + status);
        return result;
    }

    private Map<String, Object> log(String status, String detail) {
        Map<String, Object> row = new HashMap<String, Object>();
        row.put("jobName", JOB_NAME);
        row.put("status", status);
        row.put("startedAt", DateUtil.today());
        row.put("detail", detail);
        batchJobLogDao.insertJobLog(row);
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("jobName", JOB_NAME);
        result.put("status", status);
        result.put("detail", detail);
        return result;
    }
}
