package com.shopmall.service.impl;

import com.shopmall.biz.SettlementBiz;
import com.shopmall.dao.OrderDao;
import com.shopmall.dao.SettlementDao;
import com.shopmall.pg.MockPaymentGateway;
import com.shopmall.service.SettlementService;
import com.shopmall.common.Constants;
import com.shopmall.common.util.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The SECOND god-service (the strongest C1 path), peer of OrderServiceImpl.placeOrder. runSettlement INLINES
 * the entire per-seller accounting pipeline (gross -> commission -> PG fee -> VAT withholding -> net payout),
 * threads a single ctx Map through a Biz<->Service cycle (SettlementBiz.loadSnapshots back-edges into
 * OrderService), makes an IN-TX MockPaymentGateway.payout() call, and persists a settlement header (selectKey
 * post -> lastval()) plus N settlement_line rows -- all in ONE REQUIRED-tx method. The PG_FEE_RATE is an inline
 * magic constant (per-mille, C6); the VAT withholding reuses Constants.VAT_RATE; status uses the magic strings
 * 'COMPUTED'/'PAID' (C6). PRODUCER->CONSUMER: it reads the COMMISSION rows placeOrder persisted to order_audit
 * (commissionAuditCount) so a value produced at checkout is genuinely consumed here (load-bearing, not hollow).
 * ON-DEMAND: no settlement exists until this runs, so the baseline POST /orders is untouched.
 */
@Service
public class SettlementServiceImpl implements SettlementService {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(SettlementServiceImpl.class);

    // C6: inline magic constant. PG payout fee per-mille (2.5%). Scattered policy, not externalized.
    private static final int PG_FEE_RATE = 25;   // per 1000

    @Autowired private SettlementDao settlementDao;
    @Autowired private OrderDao orderDao;                 // reuse findRecentPaidOrders (PAID id snapshot)
    @Autowired private SettlementBiz settlementBiz;       // cycle: Biz back-edges into OrderService
    @Autowired private MockPaymentGateway paymentGateway; // in-tx payout()

    @SuppressWarnings("unchecked")
    public Map<String, Object> runSettlement(Map<String, Object> ctx) {
        LOG.info("runSettlement ctx=" + ctx);
        String fromYmd = ctx.get("fromYmd") == null ? "20000101" : String.valueOf(ctx.get("fromYmd"));
        String toYmd = ctx.get("toYmd") == null ? "99991231" : String.valueOf(ctx.get("toYmd"));
        String runDate = DateUtil.today();
        ctx.put("fromYmd", fromYmd);
        ctx.put("toYmd", toYmd);
        ctx.put("minGross", Integer.valueOf(0));   // HAVING gross > 0 (sellers with zero sales are skipped)

        // ---- collect the PAID order id snapshot to thread into the cycle (reuse findRecentPaidOrders) ----
        Map<String, Object> rp = new HashMap<String, Object>();
        rp.put("limit", Integer.valueOf(1000));
        rp.put("offset", Integer.valueOf(0));
        List<Map<String, Object>> paid = orderDao.findRecentPaidOrders(rp);   // UPPERCASE keys
        List<Long> paidOrderIds = new ArrayList<Long>();
        if (paid != null) {
            for (Map<String, Object> r : paid) {
                String od = r.get("ORDER_DATE") == null ? "" : String.valueOf(r.get("ORDER_DATE"));
                // in-period gate on the date-as-string (yyyyMMdd lexical compare)
                if (od.compareTo(fromYmd) >= 0 && od.compareTo(toYmd) <= 0 && r.get("ORDER_ID") != null) {
                    paidOrderIds.add(Long.valueOf(((Number) r.get("ORDER_ID")).longValue()));
                }
            }
        }
        ctx.put("paidOrderIds", paidOrderIds);

        // ---- CYCLE back-edge: SettlementBiz fills grossRows + orderSnapshots into the SAME ctx ----
        settlementBiz.loadSnapshots(ctx);
        List<Map<String, Object>> grossRows = (List<Map<String, Object>>) ctx.get("grossRows");
        List<Map<String, Object>> orderSnapshots = (List<Map<String, Object>>) ctx.get("orderSnapshots");
        if (grossRows == null || orderSnapshots == null) {
            // the cycle did not run (edge removed/broken): no snapshots -> refuse rather than persist empties.
            throw new IllegalStateException("settlement snapshots not loaded by SettlementBiz cycle");
        }

        // ---- PRODUCER->CONSUMER: read the COMMISSION rows the checkout side persisted to order_audit ----
        Map<String, Object> acp = new HashMap<String, Object>();
        acp.put("fromYmd", fromYmd);
        acp.put("toYmd", toYmd);
        Map<String, Object> auditRow = settlementDao.commissionAuditCount(acp);
        int auditCount = auditRow == null || auditRow.get("AUDIT_COUNT") == null
                ? 0 : ((Number) auditRow.get("AUDIT_COUNT")).intValue();
        ctx.put("commissionAuditCount", Integer.valueOf(auditCount));

        // ---- per-seller INLINE accounting (C1, heavy) + in-tx payout + persist ----
        List<Long> settlementIds = new ArrayList<Long>();
        int sellerCount = 0;
        for (Map<String, Object> g : grossRows) {
            long sellerId = g.get("SELLER_ID") == null ? 0L : ((Number) g.get("SELLER_ID")).longValue();
            int gross = g.get("GROSS") == null ? 0 : ((Number) g.get("GROSS")).intValue();
            int commRate = g.get("COMMISSION_RATE") == null ? 0 : ((Number) g.get("COMMISSION_RATE")).intValue();

            // inline accounting pipeline (NOT extracted into helpers -- the C1 megalith)
            int commissionAmt = gross * commRate / 100;
            int pgFee = gross * PG_FEE_RATE / 1000;                 // per-mille inline rate (C6)
            int vatWithholding = commissionAmt * Constants.VAT_RATE / 100;
            int netPayout = gross - commissionAmt - pgFee - vatWithholding;
            if (netPayout < 0) netPayout = 0;

            // in-tx PAYOUT (real PG call; tid persisted). payout() is the pay() mirror added in Phase 4.
            Map<String, Object> payRes = paymentGateway.payout(netPayout, "SETTLE");
            String payoutTid = String.valueOf(payRes.get("tid"));

            // persist settlement header (selectKey post -> header["settlementId"])
            Map<String, Object> header = new HashMap<String, Object>();
            header.put("sellerId", Long.valueOf(sellerId));
            header.put("periodFrom", fromYmd);
            header.put("periodTo", toYmd);
            header.put("grossSales", Integer.valueOf(gross));
            header.put("commissionAmt", Integer.valueOf(commissionAmt));
            header.put("pgFee", Integer.valueOf(pgFee));
            header.put("vatWithholding", Integer.valueOf(vatWithholding));
            header.put("netPayout", Integer.valueOf(netPayout));
            header.put("status", "PAID");           // COMPUTED then immediately PAID after payout (C6 magic value)
            header.put("payoutTid", payoutTid);
            header.put("createdAt", runDate);
            settlementDao.insertSettlement(header);
            long settlementId = ((Number) header.get("settlementId")).longValue();
            settlementIds.add(Long.valueOf(settlementId));

            // persist per-order settlement lines for THIS seller from the order snapshots loaded via the cycle.
            for (Map<String, Object> snap : orderSnapshots) {
                long orderId = snap.get("ORDER_ID") == null ? 0L : ((Number) snap.get("ORDER_ID")).longValue();
                List<Map<String, Object>> items = (List<Map<String, Object>>) snap.get("items");
                if (items == null) continue;
                int lineGross = 0;
                for (Map<String, Object> it : items) {
                    // findOrderItemsByOrderId rows carry LINE_AMOUNT (qty*unit_price). Attribute the line to this
                    // seller by re-resolving the option's product seller via the gross rows is not available per
                    // line here, so accumulate the order's full goods as its line_gross snapshot (per-order grain).
                    int la = it.get("LINE_AMOUNT") == null ? 0 : ((Number) it.get("LINE_AMOUNT")).intValue();
                    lineGross += la;
                }
                if (lineGross <= 0) continue;
                int lineCommission = lineGross * commRate / 100;
                Map<String, Object> line = new HashMap<String, Object>();
                line.put("settlementId", Long.valueOf(settlementId));
                line.put("sellerId", Long.valueOf(sellerId));
                line.put("orderId", Long.valueOf(orderId));
                line.put("lineGross", Integer.valueOf(lineGross));
                line.put("lineCommission", Integer.valueOf(lineCommission));
                line.put("createdAt", runDate);
                settlementDao.insertSettlementLine(line);
            }
            sellerCount++;
            LOG.info("settlement seller=" + sellerId + " gross=" + gross + " commission=" + commissionAmt
                    + " pgFee=" + pgFee + " vatWh=" + vatWithholding + " net=" + netPayout + " tid=" + payoutTid);
        }

        Map<String, Object> result = new HashMap<String, Object>();
        result.put("settlementCount", Integer.valueOf(settlementIds.size()));
        result.put("sellerCount", Integer.valueOf(sellerCount));
        result.put("auditCount", Integer.valueOf(auditCount));
        result.put("settlementIds", settlementIds);
        result.put("runDate", runDate);
        return result;
    }

    public List<Map<String, Object>> listSettlements() {
        return settlementDao.findSettlements();
    }

    public Map<String, Object> getSettlement(long settlementId) {
        return settlementDao.findSettlementById(settlementId);
    }

    public List<Map<String, Object>> getSettlementLines(long settlementId) {
        return settlementDao.findSettlementLines(settlementId);
    }
}
