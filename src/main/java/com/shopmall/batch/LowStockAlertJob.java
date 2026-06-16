package com.shopmall.batch;

import com.shopmall.dao.BatchJobLogDao;
import com.shopmall.dao.ProductDao;
import com.shopmall.common.util.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Nightly low-stock alert sweep (cron 03:30). Reads the low-stock options (findLowStockOptions puts the
 * stock-level CASE business logic in SQL, C2) and FANS OUT an alert per option through the NotificationDispatcher
 * hub (C3/C7) -> each persists a notification_log row (load-bearing). It does NOT touch stock (alert only).
 * threshold is an inline magic constant (C6). ON FRESH BOOT THIS NEVER RUNS (cron 03:30). Logged to batch_job_log.
 */
@Component
public class LowStockAlertJob {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(LowStockAlertJob.class);
    private static final String JOB_NAME = "LOW_STOCK_ALERT";   // C6 magic job key
    private static final int LOW_STOCK_THRESHOLD = 30;          // C6 inline magic: alert below 30 units

    @Autowired private ProductDao productDao;
    @Autowired private NotificationDispatcher dispatcher;
    @Autowired private BatchJobLogDao batchJobLogDao;

    public Map<String, Object> run() {
        LOG.info(JOB_NAME + " start");
        int alerts = 0;
        String status = "OK";
        try {
            Map<String, Object> p = new HashMap<String, Object>();
            p.put("threshold", Integer.valueOf(LOW_STOCK_THRESHOLD));
            List<Map<String, Object>> lows = productDao.findLowStockOptions(p);   // UPPERCASE OPTION_ID/STOCK_QTY
            if (lows != null) {
                for (Map<String, Object> r : lows) {
                    Map<String, Object> ctx = new HashMap<String, Object>();
                    ctx.put("channel", "EMAIL");   // low-stock alerts go to the ops mailbox (C6 magic channel)
                    ctx.put("target", "ops@shopmall.example");   // neutral/fictional target
                    ctx.put("payload", "LOW_STOCK optionId=" + r.get("OPTION_ID")
                            + " product=" + r.get("PRODUCT_NAME") + " stock=" + r.get("STOCK_QTY")
                            + " level=" + r.get("STOCK_LEVEL"));
                    dispatcher.dispatch(ctx);   // hub fan-out -> notification_log row (C3/C7)
                    alerts++;
                }
            }
        } catch (Exception e) {
            LOG.error(JOB_NAME + " failed", e);
            status = "ERR";
        }
        Map<String, Object> result = log(status, "alertsSent=" + alerts);
        LOG.info(JOB_NAME + " done alerts=" + alerts + " status=" + status);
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
