package com.shopmall.biz;

import com.shopmall.biz.callback.RestockEligibleCallback;
import com.shopmall.dao.MemberDao;
import com.shopmall.pg.MockPaymentGateway;
import com.shopmall.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;

/**
 * Return business component — the REVERSE mirror of OrderBiz. Participates in a reverse cross-domain cycle
 * with InventoryBiz (processReturn -> InventoryBiz.confirmRestockEligible -> recomputeRefundAfterRestock),
 * calls BACK into the service layer (OrderService.getOrderDetail) within the active return transaction
 * (back-edge, mirror of OrderBiz.usePoint's loadMemberSnapshot back-edge), and reverses the point side
 * effects via signed MemberDao.addPoint deltas. Threads the SAME ctx Map handed down by ReturnServiceImpl.
 * INTENTIONAL legacy entanglement (C3): the FINAL refund amount and restock decision are produced inside
 * the cycle callback, not by the service alone.
 */
@Component
public class ReturnBiz implements RestockEligibleCallback {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(ReturnBiz.class);

    @Autowired private InventoryBiz inventoryBiz;       // reverse mutual cycle
    @Autowired private MemberDao memberDao;             // point reversal (signed addPoint)
    @Autowired private OrderService orderService;       // back-edge (mirror of OrderBiz back-edge)
    @Autowired private MockPaymentGateway paymentGateway;

    // ctx (the SAME Map ReturnServiceImpl threads) carries on ENTRY:
    //   orderId(Long), memberId(Long), lineItems(List<Map{optionId,qty,productId}>),
    //   refundAmount(Integer, the truth-source TOTAL_PRICE), refundShipping(Integer), refundVat(Integer),
    //   usePointReversed(Integer), earnedClawback(Integer), pgTid(String).
    // processReturn DRIVES the reverse cycle (which sets ctx "restockApplied" + finalizes "refundAmount"),
    // re-asserts the order snapshot via the back-edge, reverses points, and cancels the payment.
    @SuppressWarnings("unchecked")
    public void processReturn(Map<String,Object> ctx) {
        long orderId = ((Number) ctx.get("orderId")).longValue();
        long memberId = ((Number) ctx.get("memberId")).longValue();

        // BACK-EDGE (load-bearing): re-load the order snapshot through the SERVICE layer and stash it.
        // recomputeRefundAfterRestock REQUIRES this snapshot; deleting the edge leaves it unset and the
        // callback throws -> the return cannot complete.
        Map<String,Object> snapshot = orderService.getOrderDetail(orderId);
        ctx.put("orderSnapshot", snapshot);

        // enter the REVERSE cycle: InventoryBiz contributes restockEligible, then calls BACK into
        // recomputeRefundAfterRestock (below) which is the sole writer of the final restock decision.
        inventoryBiz.confirmRestockEligible(ctx, this);

        // POINT REVERSAL (real value change; mirror of forward deductPoint + earnPointWithCap):
        //   re-credit the points the buyer SPENT, and claw back the points the order EARNED.
        int usePointReversed = ctx.get("usePointReversed") == null ? 0 : ((Number) ctx.get("usePointReversed")).intValue();
        int earnedClawback   = ctx.get("earnedClawback")   == null ? 0 : ((Number) ctx.get("earnedClawback")).intValue();
        if (usePointReversed > 0) {
            Map<String,Object> credit = new java.util.HashMap<String,Object>();
            credit.put("memberId", Long.valueOf(memberId));
            credit.put("delta", Integer.valueOf(usePointReversed));     // + : give back spent points
            memberDao.addPoint(credit);
        }
        if (earnedClawback > 0) {
            Map<String,Object> claw = new java.util.HashMap<String,Object>();
            claw.put("memberId", Long.valueOf(memberId));
            claw.put("delta", Integer.valueOf(-earnedClawback));        // - : remove points earned on the order
            memberDao.addPoint(claw);
        }
        int pointsReversed = usePointReversed - earnedClawback;
        ctx.put("pointsReversed", Integer.valueOf(pointsReversed));
        // grade may shift after the paid order is reversed; recompute on the same status=2 basis
        memberDao.recomputeGrade(memberId);

        // CANCEL the original charge (mirror of placeOrder's paymentGateway.pay). The amount is the
        // finalized refundAmount; pgTid is the persisted PG_TID from the refund-input header select.
        int refundAmount = ((Number) ctx.get("refundAmount")).intValue();
        String pgTid = ctx.get("pgTid") == null ? "" : String.valueOf(ctx.get("pgTid"));
        Map<String,Object> cancelRes = paymentGateway.cancel(pgTid, refundAmount);
        ctx.put("cancelTid", cancelRes.get("cancelTid"));
        ctx.put("refunded", cancelRes.get("refunded"));
        LOG.info("processReturn orderId=" + orderId + " refundAmount=" + refundAmount
                + " restockApplied=" + ctx.get("restockApplied") + " pointsReversed=" + pointsReversed
                + " cancelTid=" + cancelRes.get("cancelTid"));
    }

    @Override
    public void onRestockEligibleComplete(Map<String,Object> ctx) {
        recomputeRefundAfterRestock(ctx);
    }

    // REVERSE-CYCLE CALLBACK (invoked by InventoryBiz.confirmRestockEligible). Sole writer of the FINAL
    // restock decision: gated by ctx "restockEligible" (the inventory-side input). When eligible, actually
    // re-adds stock (InventoryBiz.restock); otherwise skips with a warn. Also CONFIRMS the refundAmount
    // truth-source is present and re-asserts the back-edge snapshot exists (throws if the edge was deleted).
    @SuppressWarnings("unchecked")
    public void recomputeRefundAfterRestock(Map<String,Object> ctx) {
        Object snap = ctx.get("orderSnapshot");
        if (snap == null) {
            // the back-edge did not run (edge removed). Without the snapshot the refund cannot be trusted.
            throw new IllegalStateException("order snapshot missing; back-edge to OrderService not executed");
        }
        Object eligibleObj = ctx.get("restockEligible");
        boolean restockEligible = eligibleObj != null && ((Boolean) eligibleObj).booleanValue();
        boolean restockApplied = false;
        if (restockEligible) {
            inventoryBiz.restock(ctx);   // actually re-add the deducted stock
            restockApplied = true;
        } else {
            LOG.warn("restock not applied (a returned option is not ON_SALE); stock left unchanged");
        }
        ctx.put("restockApplied", Boolean.valueOf(restockApplied));
        // refundAmount truth-source = TOTAL_PRICE already in ctx; clamp non-negative as the final write.
        int refundAmount = ctx.get("refundAmount") == null ? 0 : ((Number) ctx.get("refundAmount")).intValue();
        refundAmount = com.shopmall.common.util.MoneyUtil.clampNonNegative(refundAmount);
        ctx.put("refundAmount", Integer.valueOf(refundAmount));   // <-- final writer of refundAmount
        LOG.debug("recomputeRefundAfterRestock restockEligible=" + restockEligible
                + " restockApplied=" + restockApplied + " refundAmount=" + refundAmount);
    }
}
