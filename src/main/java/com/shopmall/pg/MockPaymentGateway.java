package com.shopmall.pg;

import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class MockPaymentGateway {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(MockPaymentGateway.class);

    public Map<String, Object> pay(int amount, String payMethod) {
        LOG.info("pay amount=" + amount + " payMethod=" + payMethod);
        try {
            // emulate PG round-trip latency
            Thread.sleep(50);
        } catch (InterruptedException e) {
            LOG.warn("PG sleep interrupted", e);
        }
        Map<String, Object> res = new HashMap<String, Object>();
        res.put("approved", Boolean.TRUE);
        res.put("tid", "TID-" + amount);
        res.put("approvalNo", "APPROVAL-" + amount);
        return res;
    }

    // mirror of pay(); the RMA refund path cancels the ORIGINAL charge. DO NOT touch pay().
    // The cancelTid is symmetric to pay()'s tid: pay() -> "TID-"+amount, cancel() -> "CANCEL-"+tid.
    public Map<String, Object> cancel(String tid, int amount) {
        LOG.info("cancel tid=" + tid + " amount=" + amount);
        try {
            // emulate PG round-trip latency (mirror of pay())
            Thread.sleep(50);
        } catch (InterruptedException e) {
            LOG.warn("PG cancel sleep interrupted", e);
        }
        Map<String, Object> res = new HashMap<String, Object>();
        res.put("cancelled", Boolean.TRUE);
        res.put("cancelTid", "CANCEL-" + tid);     // symmetric to pay()'s tid = "TID-" + amount
        res.put("refunded", Integer.valueOf(amount));
        return res;
    }

    // Phase 4: marketplace settlement PAYOUT. Mirror of pay() for the OUTBOUND seller-payout leg (settlement
    // disburses net_payout to a seller). DO NOT touch pay()/cancel(). The tid is symmetric to pay()'s:
    // pay() -> "TID-"+amount, payout() -> "PAYOUT-"+amount. Called IN-TX by SettlementServiceImpl.runSettlement
    // so the payout + settlement persist are atomic; the returned tid is persisted as settlement.payout_tid.
    public Map<String, Object> payout(int amount, String payMethod) {
        LOG.info("payout amount=" + amount + " payMethod=" + payMethod);
        try {
            // emulate PG round-trip latency (mirror of pay())
            Thread.sleep(50);
        } catch (InterruptedException e) {
            LOG.warn("PG payout sleep interrupted", e);
        }
        Map<String, Object> res = new HashMap<String, Object>();
        res.put("approved", Boolean.TRUE);
        res.put("tid", "PAYOUT-" + amount);
        res.put("approvalNo", "PAYOUT-APPROVAL-" + amount);
        return res;
    }

    // Phase 5: PG INQUIRY mirror (read-side status lookup for the daily reconcile). Mirror of pay()/payout() for
    // the inbound inquiry leg. DO NOT touch pay()/cancel()/payout(). tid is symmetric: pay() -> "TID-"+amount,
    // inquiry() -> "INQUIRY-"+tid. Returns a canned found/status map after the simulated latency.
    public Map<String, Object> inquiry(String tid) {
        LOG.info("inquiry tid=" + tid);
        try {
            // emulate PG round-trip latency (mirror of pay())
            Thread.sleep(50);
        } catch (InterruptedException e) {
            LOG.warn("PG inquiry sleep interrupted", e);
        }
        Map<String, Object> res = new HashMap<String, Object>();
        res.put("found", Boolean.TRUE);
        res.put("tid", "INQUIRY-" + tid);
        res.put("status", "APPROVED");
        return res;
    }

    // Phase 5: PG RECONCILE mirror (the daily reconcile records a reconcile transaction). Mirror of payout() for
    // the reconcile leg. DO NOT touch pay()/cancel()/payout(). tid is symmetric: reconcile() -> "RECONCILE-"+amount.
    public Map<String, Object> reconcile(int amount, String payMethod) {
        LOG.info("reconcile amount=" + amount + " payMethod=" + payMethod);
        try {
            // emulate PG round-trip latency (mirror of pay())
            Thread.sleep(50);
        } catch (InterruptedException e) {
            LOG.warn("PG reconcile sleep interrupted", e);
        }
        Map<String, Object> res = new HashMap<String, Object>();
        res.put("reconciled", Boolean.TRUE);
        res.put("tid", "RECONCILE-" + amount);
        res.put("approvalNo", "RECONCILE-APPROVAL-" + amount);
        return res;
    }
}
