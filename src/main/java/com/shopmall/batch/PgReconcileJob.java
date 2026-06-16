package com.shopmall.batch;

import com.shopmall.dao.BatchJobLogDao;
import com.shopmall.dao.PgTransactionDao;
import com.shopmall.pg.MockPaymentGateway;
import com.shopmall.common.util.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Daily PG reconcile batch (cron 04:00, ★C2). Runs the LEFT-JOIN + CASE reconcileMismatches SQL (reconciliation
 * business logic in SQL), then for each PAID order classified 'MISMATCH' (no matching PG ledger row) it calls the
 * MockPaymentGateway.reconcile mirror and PERSISTS a RECONCILE pg_transaction row (load-bearing -- the mismatch
 * detection drives real ledger writes). The job is auto-commit (outside the tx pointcut, C4) and re-enters the
 * PG/ledger layer from a non-controller entry point (C3). ON FRESH BOOT THIS NEVER RUNS (cron 04:00); the orders
 * table is empty at boot so there are 0 mismatches anyway. Logged to batch_job_log.
 */
@Component
public class PgReconcileJob {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(PgReconcileJob.class);
    private static final String JOB_NAME = "PG_RECONCILE";   // C6 magic job key

    @Autowired private PgTransactionDao pgTransactionDao;
    @Autowired private MockPaymentGateway paymentGateway;
    @Autowired private BatchJobLogDao batchJobLogDao;

    public Map<String, Object> run() {
        LOG.info(JOB_NAME + " start");
        int checked = 0, mismatched = 0;
        String status = "OK";
        try {
            Map<String, Object> p = new HashMap<String, Object>();
            p.put("fromYmd", "20000101");   // C6 wide-open bounds (daily close reconciles all-to-date)
            p.put("toYmd", "99991231");
            List<Map<String, Object>> rows = pgTransactionDao.reconcileMismatches(p);   // UPPERCASE keys
            if (rows != null) {
                for (Map<String, Object> r : rows) {
                    checked++;
                    if (!"MISMATCH".equals(String.valueOf(r.get("RECONCILE_STATUS")))) continue;
                    mismatched++;
                    int amount = r.get("ORDER_AMOUNT") == null ? 0 : ((Number) r.get("ORDER_AMOUNT")).intValue();
                    long orderId = r.get("ORDER_ID") == null ? 0L : ((Number) r.get("ORDER_ID")).longValue();
                    Map<String, Object> rec = paymentGateway.reconcile(amount, "RECONCILE");   // mirror call
                    Map<String, Object> tx = new HashMap<String, Object>();
                    tx.put("orderId", Long.valueOf(orderId));
                    tx.put("settlementId", null);
                    tx.put("txType", "RECONCILE");        // C6 magic tx_type
                    tx.put("tid", String.valueOf(rec.get("tid")));
                    tx.put("amount", Integer.valueOf(amount));
                    tx.put("createdAt", DateUtil.today());
                    pgTransactionDao.insertPgTx(tx);      // load-bearing RECONCILE ledger write (C3)
                }
            }
        } catch (Exception e) {
            LOG.error(JOB_NAME + " failed", e);
            status = "ERR";
        }
        Map<String, Object> result = log(status, "checked=" + checked + " mismatched=" + mismatched);
        LOG.info(JOB_NAME + " done checked=" + checked + " mismatched=" + mismatched + " status=" + status);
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
