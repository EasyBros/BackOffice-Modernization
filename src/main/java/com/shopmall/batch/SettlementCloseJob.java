package com.shopmall.batch;

import com.shopmall.dao.BatchJobLogDao;
import com.shopmall.service.SettlementService;
import com.shopmall.common.util.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Nightly settlement-close (cron 03:40). The job itself is auto-commit (outside the tx pointcut, C4), but it
 * DELEGATES to SettlementService.runSettlement -- the Phase 4 REQUIRED-tx god-service -- so the in-tx payout +
 * settlement(+line) persist happen atomically and the whole god path is RE-ENTERED from a non-controller entry
 * point (C1/C3). ON FRESH BOOT THIS NEVER RUNS (cron 03:40) -> no settlement rows at the baseline. Logged.
 */
@Component
public class SettlementCloseJob {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(SettlementCloseJob.class);
    private static final String JOB_NAME = "SETTLEMENT_CLOSE";   // C6 magic job key

    @Autowired private SettlementService settlementService;
    @Autowired private BatchJobLogDao batchJobLogDao;

    public Map<String, Object> run() {
        LOG.info(JOB_NAME + " start");
        String status = "OK";
        String detail;
        try {
            Map<String, Object> ctx = new HashMap<String, Object>();
            ctx.put("fromYmd", "20000101");   // C6 wide-open period bounds (legacy nightly close = all-to-date)
            ctx.put("toYmd", "99991231");
            Map<String, Object> r = settlementService.runSettlement(ctx);   // REQUIRED-tx god re-entry (C1/C3)
            detail = "settlementCount=" + r.get("settlementCount") + " sellerCount=" + r.get("sellerCount")
                    + " auditCount=" + r.get("auditCount");
        } catch (Exception e) {
            LOG.error(JOB_NAME + " failed", e);
            status = "ERR";
            detail = "error=" + e.getMessage();
        }
        Map<String, Object> result = log(status, detail);
        LOG.info(JOB_NAME + " done status=" + status + " " + detail);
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
