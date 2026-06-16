package com.shopmall.batch;

import com.shopmall.dao.BatchJobLogDao;
import com.shopmall.dao.MemberDao;
import com.shopmall.common.util.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Nightly point-expiry sweep (cron 03:10). Re-enters MemberDao from the scheduler (C3/C4, auto-commit per row)
 * and ACTUALLY mutates member.point via addPoint with a NEGATIVE delta (load-bearing, not hollow). The expiry
 * unit is an inline magic constant (C6). Guards against driving point below zero. ON FRESH BOOT THIS NEVER RUNS
 * (cron 03:10); the on-demand point change is observed only in the post-batch regression. Logged to batch_job_log.
 */
@Component
public class PointExpiryJob {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(PointExpiryJob.class);
    private static final String JOB_NAME = "POINT_EXPIRY";   // C6 magic job key
    private static final int EXPIRY_UNIT = 100;              // C6 inline magic: points expired per member per run

    @Autowired private MemberDao memberDao;
    @Autowired private BatchJobLogDao batchJobLogDao;

    public Map<String, Object> run() {
        LOG.info(JOB_NAME + " start");
        int expiredTotal = 0;
        String status = "OK";
        try {
            String[] grades = {"A", "B", "C"};   // C6 scattered grade enum
            for (String grade : grades) {
                List<Map<String, Object>> members = memberDao.findMembersByGrade(grade);   // UPPERCASE MEMBER_ID/POINT
                if (members == null) continue;
                for (Map<String, Object> m : members) {
                    Object idObj = m.get("MEMBER_ID");
                    if (idObj == null) continue;
                    int point = m.get("POINT") == null ? 0 : ((Number) m.get("POINT")).intValue();
                    int expire = Math.min(point, EXPIRY_UNIT);   // never drive point below zero
                    if (expire <= 0) continue;
                    Map<String, Object> p = new HashMap<String, Object>();
                    p.put("memberId", Long.valueOf(((Number) idObj).longValue()));
                    p.put("delta", Integer.valueOf(-expire));    // NEGATIVE delta -> point = point - expire
                    memberDao.addPoint(p);                       // per-row auto-commit (C4), real mutation
                    expiredTotal += expire;
                }
            }
        } catch (Exception e) {
            LOG.error(JOB_NAME + " failed", e);
            status = "ERR";
        }
        Map<String, Object> result = log(status, "pointsExpired=" + expiredTotal);
        LOG.info(JOB_NAME + " done expired=" + expiredTotal + " status=" + status);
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
