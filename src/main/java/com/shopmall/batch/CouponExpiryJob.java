package com.shopmall.batch;

import com.shopmall.dao.BatchJobLogDao;
import com.shopmall.dao.CouponDao;
import com.shopmall.common.util.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Nightly coupon-expiry sweep (cron 03:20). Finds unused coupons expiring within EXPIRY_WINDOW_DAYS (the
 * findExpiringCoupons SQL puts the BETWEEN business logic in SQL, C2) and flips each to used_yn='Y' via markUsed
 * (a real per-row auto-commit mutation, C3/C4). The window is an inline magic constant (C6). ON FRESH BOOT THIS
 * NEVER RUNS (cron 03:20); seeded coupons (WELCOME10/SAVE5000 used_yn='N') are untouched at boot. Logged.
 */
@Component
public class CouponExpiryJob {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(CouponExpiryJob.class);
    private static final String JOB_NAME = "COUPON_EXPIRY";   // C6 magic job key
    private static final int EXPIRY_WINDOW_DAYS = 7;          // C6 inline magic: sweep coupons expiring within 7d

    @Autowired private CouponDao couponDao;
    @Autowired private BatchJobLogDao batchJobLogDao;

    public Map<String, Object> run() {
        LOG.info(JOB_NAME + " start");
        int expired = 0;
        String status = "OK";
        try {
            String today = DateUtil.today();
            Map<String, Object> p = new HashMap<String, Object>();
            p.put("today", today);
            p.put("untilYmd", DateUtil.addDays(today, EXPIRY_WINDOW_DAYS));
            List<Map<String, Object>> coupons = couponDao.findExpiringCoupons(p);   // UPPERCASE COUPON_ID
            if (coupons != null) {
                for (Map<String, Object> c : coupons) {
                    Object idObj = c.get("COUPON_ID");
                    if (idObj == null) continue;
                    couponDao.markUsed(((Number) idObj).longValue());   // per-row auto-commit (C4): used_yn='Y'
                    expired++;
                }
            }
        } catch (Exception e) {
            LOG.error(JOB_NAME + " failed", e);
            status = "ERR";
        }
        Map<String, Object> result = log(status, "couponsExpired=" + expired);
        LOG.info(JOB_NAME + " done expired=" + expired + " status=" + status);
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
