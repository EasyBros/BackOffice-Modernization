package com.shopmall.service.impl;

import com.shopmall.dao.MemberDao;
import com.shopmall.dao.OrderDao;
import com.shopmall.dao.ProductDao;
import com.shopmall.dao.ReturnDao;
import com.shopmall.biz.ReturnBiz;
import com.shopmall.service.OrderService;
import com.shopmall.service.ReturnService;
import com.shopmall.common.Constants;
import com.shopmall.common.util.DateUtil;
import com.shopmall.common.util.MoneyUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * RMA REVERSE god-service — the codebase's SECOND god-service, the inline mirror of
 * OrderServiceImpl.placeOrder run BACKWARDS. requestReturn re-derives the refundable amount from the
 * PERSISTED order (reversing the inclusive-VAT carve-out, the shipping charge, the points used, the
 * coupon discount) ALL INLINE (C1: heavy business logic in one method), drives ReturnBiz (reverse cycle +
 * back-edge), reverses stock and points, cancels the payment, writes status 5 DIRECTLY through OrderDao
 * (bypassing OrderService.updateOrderStatus's 1..4 guard — C4 role-blur on the status-write path), and
 * persists a return_request row. Genuinely load-bearing: everything really happens on POST .../return,
 * but NONE of it touches the POST /orders baseline (returns exist only after a separate request).
 *
 * Single truth-source for refundAmount = the persisted orders.total_price (= amountDue). The inline
 * reconstruction (goods + shipping + VAT carve-out) is RE-VALIDATION only: a mismatch is logged (LOG.warn)
 * and does NOT block the refund (forward discount/points legitimately make goods+shipping != total_price).
 */
@Service
public class ReturnServiceImpl implements ReturnService {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(ReturnServiceImpl.class);

    @Autowired private ReturnDao returnDao;
    @Autowired private OrderDao orderDao;          // direct status-write (status 5 bypasses the service guard)
    @Autowired private ProductDao productDao;      // re-read option CATEGORY for the inline VAT reconstruction
    @Autowired private MemberDao memberDao;
    @Autowired private OrderService orderService;  // back-edge snapshot (mirror of forward)
    @Autowired private ReturnBiz returnBiz;

    @SuppressWarnings({"unchecked", "rawtypes"})
    public Map<String, Object> requestReturn(Map<String, Object> param) {
        LOG.debug("requestReturn param=" + param);
        long orderId = Long.parseLong(String.valueOf(param.get("orderId")));
        String reason = param.get("reason") == null ? "" : String.valueOf(param.get("reason"));
        String today = DateUtil.today();

        // 1) BACK-EDGE: order snapshot (header + items) through the service layer.
        Map<String,Object> detail = orderService.getOrderDetail(orderId);
        if (detail == null) {
            return rejected(orderId, 0L, today, 0, "order not found");
        }
        long memberId = ((Number) detail.get("MEMBER_ID")).longValue();

        // 2) Refund-input header (pg_tid/approval_no that findOrderHeader omits) for the payment cancel.
        Map<String,Object> refundHeader = returnDao.findOrderForRefund(orderId);
        if (refundHeader == null) {
            return rejected(orderId, memberId, today, 0, "refund header not found");
        }
        int persistedTotal = ((Number) refundHeader.get("TOTAL_PRICE")).intValue();    // = amountDue
        int persistedShip  = refundHeader.get("SHIPPING_FEE") == null ? 0 : ((Number) refundHeader.get("SHIPPING_FEE")).intValue();
        int persistedVat   = refundHeader.get("VAT") == null ? 0 : ((Number) refundHeader.get("VAT")).intValue();
        String pgTid       = refundHeader.get("PG_TID") == null ? "" : String.valueOf(refundHeader.get("PG_TID"));

        // 3) C2: SQL-embedded eligibility/restock decision (7-day window, already-returned, refundability).
        String windowStart = DateUtil.addDays(today, -Constants.RETURN_WINDOW_DAYS);
        Map<String,Object> elig = new HashMap<String,Object>();
        elig.put("orderId", Long.valueOf(orderId));
        elig.put("windowStart", windowStart);
        Map<String,Object> eligRow = returnDao.checkEligibility(elig);
        String eligibility = eligRow == null ? "NOT_REFUNDABLE" : String.valueOf(eligRow.get("ELIGIBILITY"));
        if (!"ELIGIBLE".equals(eligibility)) {
            // refusal path is ALSO persisted (REJECTED) — load-bearing branch, no side effects on stock/points.
            LOG.warn("return rejected orderId=" + orderId + " eligibility=" + eligibility);
            return rejected(orderId, memberId, today, 0, "ineligible: " + eligibility);
        }

        // 4) C1 INLINE refund reconstruction (placeOrder math reversed). Truth-source = persistedTotal.
        List<Map<String,Object>> items = (List<Map<String,Object>>) detail.get("items");
        List<Map<String,Object>> lineItems = new ArrayList<Map<String,Object>>();
        List<Integer> goodsParts = new ArrayList<Integer>();
        int reTaxableBase = 0;
        if (items != null) {
            for (Map<String,Object> it : items) {
                long optionId = ((Number) it.get("OPTION_ID")).longValue();
                int qty = ((Number) it.get("QTY")).intValue();
                int unitPrice = ((Number) it.get("UNIT_PRICE")).intValue();
                int lineAmt = unitPrice * qty;
                goodsParts.add(Integer.valueOf(lineAmt));
                // re-read CATEGORY to reverse the VAT carve-out exactly as the forward path computed it
                Map<String,Object> opt = productDao.findOptionById(optionId);
                String cat = opt == null ? "" : String.valueOf(opt.get("CATEGORY"));
                if (!"BOOKS".equals(cat)) reTaxableBase += lineAmt;
                Map<String,Object> li = new HashMap<String,Object>();
                li.put("optionId", Long.valueOf(optionId));
                li.put("qty", Integer.valueOf(qty));
                li.put("productId", opt == null ? null : opt.get("PRODUCT_ID"));
                lineItems.add(li);
            }
        }
        int refundGoods = MoneyUtil.sum(goodsParts);
        // inclusive-VAT carve-out reconstruction (mirror of placeOrder), informational re-validation
        int reSupply = reTaxableBase * 100 / (100 + Constants.VAT_RATE);
        int reVat = reTaxableBase - reSupply;
        int refundShipping = persistedShip;
        int refundAmount = MoneyUtil.clampNonNegative(persistedTotal);   // truth-source
        // re-validation: goods + shipping is the pre-discount/pre-point figure; persistedTotal already had
        // discounts/points removed, so goods+shipping >= persistedTotal in general. Warn only on inversion.
        if (refundGoods + refundShipping < persistedTotal) {
            LOG.warn("refund reconstruction below persisted total orderId=" + orderId
                    + " goods=" + refundGoods + " ship=" + refundShipping + " persistedTotal=" + persistedTotal);
        }
        if (reVat != persistedVat) {
            LOG.warn("reconstructed VAT " + reVat + " != persisted VAT " + persistedVat + " (orderId=" + orderId + ")");
        }

        // 5) Point reversal inputs (re-derived from persisted data; mirror of forward use/earn):
        //   - usePointReversed: points the buyer spent. Forward persisted total = payAmount + shipping, with
        //     payAmount = goods - discount - gradeDiscount - usePoint. We reverse the SPENT points the order
        //     header lets us recover as (refundGoods + refundShipping - persistedTotal) clamped >=0 (the sum
        //     of discount+gradeDiscount+usePoint). To reverse ONLY points (not coupons), we credit that delta
        //     as goodwill point return — period-authentic "refund as points" policy. This is the new RMA
        //     regression value, fully documented in Task 12 (it does NOT affect POST /orders).
        //   - earnedClawback: points earned on this paid order = persistedTotal/payAmount-based accrual.
        //     We claw back the inclusive earn estimate POINT_EARN at the configured rate on goods.
        int spentDelta = MoneyUtil.clampNonNegative(refundGoods + refundShipping - persistedTotal);
        int usePointReversed = spentDelta;
        // earned clawback: grade-aware accrual on the goods (1% base + grade bonus), capped like the forward path
        Map<String,Object> gradeBenefit = memberDao.findGradeBenefit(memberId);
        int gradeRatePct = gradeBenefit != null && gradeBenefit.get("POINT_RATE_PCT") != null
                ? ((Number) gradeBenefit.get("POINT_RATE_PCT")).intValue() : 0;
        int earnedBase = refundGoods * 1 / 100;
        int earnedBonus = refundGoods * gradeRatePct / 100;
        int earnedClawback = MoneyUtil.min(earnedBase + earnedBonus, 50000);

        // 6) ctx Map (mirror of placeOrder's threaded param) handed to ReturnBiz.
        Map<String,Object> ctx = new HashMap<String,Object>();
        ctx.put("orderId", Long.valueOf(orderId));
        ctx.put("memberId", Long.valueOf(memberId));
        ctx.put("lineItems", lineItems);
        ctx.put("refundAmount", Integer.valueOf(refundAmount));
        ctx.put("refundShipping", Integer.valueOf(refundShipping));
        ctx.put("refundVat", Integer.valueOf(reVat));
        ctx.put("usePointReversed", Integer.valueOf(usePointReversed));
        ctx.put("earnedClawback", Integer.valueOf(earnedClawback));
        ctx.put("pgTid", pgTid);

        // 7) REVERSE cycle + back-edge + point reversal + payment cancel (ReturnBiz drives it).
        returnBiz.processReturn(ctx);

        // recover the finalized values written back into ctx by the cycle
        int finalRefund = ((Number) ctx.get("refundAmount")).intValue();
        boolean restockApplied = Boolean.TRUE.equals(ctx.get("restockApplied"));
        int pointsReversed = ctx.get("pointsReversed") == null ? 0 : ((Number) ctx.get("pointsReversed")).intValue();
        String cancelTid = ctx.get("cancelTid") == null ? "" : String.valueOf(ctx.get("cancelTid"));

        // 8) status 5 written DIRECTLY through OrderDao (OrderService.updateOrderStatus would throw on 5).
        Map<String,Object> su = new HashMap<String,Object>();
        su.put("orderId", Long.valueOf(orderId));
        su.put("status", Integer.valueOf(Constants.STATUS_RETURNED));
        orderDao.updateStatus(su);

        // 9) persist the return_request row (REFUNDED).
        Map<String,Object> row = new HashMap<String,Object>();
        row.put("orderId", Long.valueOf(orderId));
        row.put("memberId", Long.valueOf(memberId));
        row.put("requestDate", today);
        row.put("status", "REFUNDED");
        row.put("refundAmount", Integer.valueOf(finalRefund));
        row.put("restockYn", restockApplied ? "Y" : "N");
        row.put("pointsReversed", Integer.valueOf(pointsReversed));
        row.put("reason", reason);
        row.put("createdAt", today);
        returnDao.insertReturn(row);

        Map<String,Object> result = new HashMap<String,Object>();
        result.put("returnId", row.get("returnId"));
        result.put("orderId", Long.valueOf(orderId));
        result.put("refundAmount", Integer.valueOf(finalRefund));
        result.put("restockApplied", Boolean.valueOf(restockApplied));
        result.put("pointsReversed", Integer.valueOf(pointsReversed));
        result.put("cancelTid", cancelTid);
        result.put("statusLabel", "RETURNED");
        LOG.info("requestReturn done orderId=" + orderId + " returnId=" + row.get("returnId")
                + " refundAmount=" + finalRefund + " restockApplied=" + restockApplied
                + " pointsReversed=" + pointsReversed + " cancelTid=" + cancelTid);
        return result;
    }

    // refusal path: persist a REJECTED return_request (no stock/point/payment side effects) and return it.
    private Map<String,Object> rejected(long orderId, long memberId, String today, int refundAmount, String reason) {
        Map<String,Object> row = new HashMap<String,Object>();
        row.put("orderId", Long.valueOf(orderId));
        row.put("memberId", Long.valueOf(memberId));
        row.put("requestDate", today);
        row.put("status", "REJECTED");
        row.put("refundAmount", Integer.valueOf(refundAmount));
        row.put("restockYn", "N");
        row.put("pointsReversed", Integer.valueOf(0));
        row.put("reason", reason);
        row.put("createdAt", today);
        returnDao.insertReturn(row);
        Map<String,Object> result = new HashMap<String,Object>();
        result.put("returnId", row.get("returnId"));
        result.put("orderId", Long.valueOf(orderId));
        result.put("refundAmount", Integer.valueOf(refundAmount));
        result.put("rejected", Boolean.TRUE);
        result.put("reason", reason);
        return result;
    }

    public List<Map<String, Object>> getReturnHistory(long memberId) {
        return returnDao.findReturnsByMember(memberId);
    }
}
