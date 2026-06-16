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
 * Nightly grade-recompute sweep (cron 03:00). A C3/C4 NON-CONTROLLER re-entry point: the scheduler (not a
 * controller) drives MemberDao straight from a @Component.run() that is OUTSIDE the service.impl tx pointcut, so
 * every recomputeGrade is its own auto-commit statement (the authentic per-row batch anti-pattern). It re-uses
 * the existing CASE-on-SUM(orders.total_price) grade SQL. ON FRESH BOOT THIS NEVER RUNS (cron 03:00) -- there are
 * 0 PAID orders seeded, so an on-demand run would push members to 'C'; that change is observed ONLY in the
 * separate post-batch regression, never in the fresh-boot baseline. Every run is logged to batch_job_log.
 */
@Component
public class GradeRecomputeJob {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(GradeRecomputeJob.class);
    private static final String JOB_NAME = "GRADE_RECOMPUTE";   // C6 magic job key

    @Autowired private MemberDao memberDao;
    @Autowired private BatchJobLogDao batchJobLogDao;

    public Map<String, Object> run() {
        LOG.info(JOB_NAME + " start");
        int touched = 0;
        String status = "OK";
        try {
            List<Map<String, Object>> dist = memberDao.findGradeDistribution();   // UPPERCASE GRADE/CNT
            if (dist != null) {
                for (Map<String, Object> d : dist) {
                    Object gObj = d.get("GRADE");
                    if (gObj == null) continue;
                    String grade = String.valueOf(gObj);
                    List<Map<String, Object>> members = memberDao.findMembersByGrade(grade);   // UPPERCASE MEMBER_ID
                    if (members == null) continue;
                    for (Map<String, Object> m : members) {
                        Object idObj = m.get("MEMBER_ID");
                        if (idObj == null) continue;
                        memberDao.recomputeGrade(((Number) idObj).longValue());   // per-row auto-commit (C4)
                        touched++;
                    }
                }
            }
        } catch (Exception e) {
            LOG.error(JOB_NAME + " failed", e);
            status = "ERR";
        }
        Map<String, Object> result = log(status, "membersTouched=" + touched);
        LOG.info(JOB_NAME + " done touched=" + touched + " status=" + status);
        return result;
    }

    private Map<String, Object> log(String status, String detail) {
        Map<String, Object> row = new HashMap<String, Object>();
        row.put("jobName", JOB_NAME);
        row.put("status", status);
        row.put("startedAt", DateUtil.today());
        row.put("detail", detail);
        batchJobLogDao.insertJobLog(row);   // selectKey -> jobLogId
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("jobName", JOB_NAME);
        result.put("status", status);
        result.put("detail", detail);
        return result;
    }
}
