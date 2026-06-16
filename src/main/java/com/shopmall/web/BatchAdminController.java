package com.shopmall.web;

import com.shopmall.batch.CouponExpiryJob;
import com.shopmall.batch.ErpStockFeedJob;
import com.shopmall.batch.GradeRecomputeJob;
import com.shopmall.batch.LowStockAlertJob;
import com.shopmall.batch.NotificationRetryJob;
import com.shopmall.batch.PgReconcileJob;
import com.shopmall.batch.PointExpiryJob;
import com.shopmall.batch.SettlementCloseJob;
import com.shopmall.dao.BatchJobLogDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.servlet.http.HttpSession;

/**
 * Batch admin console (C4: lives in com.shopmall.web, OUTSIDE the service.impl tx pointcut, so it only guards +
 * triggers; each job.run() drives its own auto-commit statements / delegated REQUIRED-tx leg). Guards /admin/batch/**
 * with the same in-handler HttpSession check as AdminController/SettlementController (NO Spring Security). The
 * trigger buttons call the SAME deterministic run() the nightly cron calls, so we can smoke jobs ON DEMAND without
 * waiting for 03:00-04:15 -- and the post-batch regression (grade/point/coupon/stock changes) is observable here,
 * SEPARATE from the fresh-boot baseline.
 */
@Controller
public class BatchAdminController {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(BatchAdminController.class);

    @Autowired private GradeRecomputeJob gradeRecomputeJob;
    @Autowired private PointExpiryJob pointExpiryJob;
    @Autowired private CouponExpiryJob couponExpiryJob;
    @Autowired private LowStockAlertJob lowStockAlertJob;
    @Autowired private SettlementCloseJob settlementCloseJob;
    @Autowired private NotificationRetryJob notificationRetryJob;
    @Autowired private PgReconcileJob pgReconcileJob;
    @Autowired private ErpStockFeedJob erpStockFeedJob;
    @Autowired private BatchJobLogDao batchJobLogDao;

    private boolean authed(HttpSession session) {
        return session.getAttribute("adminUser") != null;
    }

    @RequestMapping(value = "/admin/batch", method = RequestMethod.GET)
    public String console(Model model, HttpSession session) {
        if (!authed(session)) return "redirect:/admin/login";
        model.addAttribute("jobLogs", batchJobLogDao.findJobLogs());
        model.addAttribute("navTab", "batch");
        return "admin/batchConsole";
    }

    @RequestMapping(value = "/admin/batch/grade/run", method = RequestMethod.POST)
    public String runGrade(HttpSession session) {
        if (!authed(session)) return "redirect:/admin/login";
        LOG.info("on-demand grade=" + gradeRecomputeJob.run());
        return "redirect:/admin/batch";
    }

    @RequestMapping(value = "/admin/batch/point/run", method = RequestMethod.POST)
    public String runPoint(HttpSession session) {
        if (!authed(session)) return "redirect:/admin/login";
        LOG.info("on-demand point=" + pointExpiryJob.run());
        return "redirect:/admin/batch";
    }

    @RequestMapping(value = "/admin/batch/coupon/run", method = RequestMethod.POST)
    public String runCoupon(HttpSession session) {
        if (!authed(session)) return "redirect:/admin/login";
        LOG.info("on-demand coupon=" + couponExpiryJob.run());
        return "redirect:/admin/batch";
    }

    @RequestMapping(value = "/admin/batch/lowstock/run", method = RequestMethod.POST)
    public String runLowStock(HttpSession session) {
        if (!authed(session)) return "redirect:/admin/login";
        LOG.info("on-demand lowstock=" + lowStockAlertJob.run());
        return "redirect:/admin/batch";
    }

    @RequestMapping(value = "/admin/batch/settlement/run", method = RequestMethod.POST)
    public String runSettlement(HttpSession session) {
        if (!authed(session)) return "redirect:/admin/login";
        LOG.info("on-demand settlement=" + settlementCloseJob.run());
        return "redirect:/admin/batch";
    }

    @RequestMapping(value = "/admin/batch/notify-retry/run", method = RequestMethod.POST)
    public String runNotifyRetry(HttpSession session) {
        if (!authed(session)) return "redirect:/admin/login";
        LOG.info("on-demand notify-retry=" + notificationRetryJob.run());
        return "redirect:/admin/batch";
    }

    @RequestMapping(value = "/admin/batch/pg-reconcile/run", method = RequestMethod.POST)
    public String runPgReconcile(HttpSession session) {
        if (!authed(session)) return "redirect:/admin/login";
        LOG.info("on-demand pg-reconcile=" + pgReconcileJob.run());
        return "redirect:/admin/batch";
    }

    @RequestMapping(value = "/admin/batch/erp-feed/run", method = RequestMethod.POST)
    public String runErpFeed(HttpSession session) {
        if (!authed(session)) return "redirect:/admin/login";
        LOG.info("on-demand erp-feed=" + erpStockFeedJob.run());
        return "redirect:/admin/batch";
    }
}
