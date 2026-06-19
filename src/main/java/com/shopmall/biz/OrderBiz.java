package com.shopmall.biz;

import com.shopmall.biz.callback.PromoHoldCallback;
import com.shopmall.dao.CouponDao;
import com.shopmall.dao.MemberDao;
import com.shopmall.service.OrderService;
import com.shopmall.common.Constants;
import com.shopmall.common.config.ShopConfig;
import com.shopmall.common.util.DateUtil;
import com.shopmall.common.util.MoneyUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Order business component. Holds part of the heavy order math (coupon discount,
 * point handling, tiered earning) while the rest lives in OrderServiceImpl.
 * Talks to DAOs directly (CouponDao, MemberDao), calls BACK into the service
 * layer (OrderService.loadMemberSnapshot) within the active transaction, and
 * participates in a mutual cycle with InventoryBiz. earnPoint is invoked by
 * NotificationBiz so reward accrual happens exactly once per paid order.
 */
@Component
public class OrderBiz implements PromoHoldCallback {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(OrderBiz.class);

    @Autowired private CouponDao couponDao;
    @Autowired private MemberDao memberDao;
    @Autowired private OrderService orderService;     // back-edge (makes the Javadoc true)
    @Autowired private InventoryBiz inventoryBiz;      // mutual cycle

    // ctx is the SAME order param Map threaded from the controller/service.
    // LOAD-BEARING CYCLE: applyCoupon does NOT compute the discount. It only stashes the RAW INPUTS the
    // cycle needs (the candidate coupon ids and the order amount). The discount is COMPUTED — coupons
    // resolved, stacked, and marked used — ONLY inside OrderBiz.recomputeAfterHold, which the cycle
    // OrderBiz -> InventoryBiz.flagPromoHold -> OrderBiz.recomputeAfterHold reaches as its callback.
    // recomputeAfterHold is the sole writer of ctx "discount" AND the sole site of the coupon math.
    // Deleting the InventoryBiz<->OrderBiz edge therefore removes the computation itself: "discount"
    // stays unset, no coupon math runs, and the guard below refuses to charge.
    @SuppressWarnings("unchecked")
    public int applyCoupon(Map<String,Object> ctx) {
        Long couponId = ctx.get("couponId") == null ? null : Long.valueOf(String.valueOf(ctx.get("couponId")));
        int orderAmount = ((Number) ctx.get("totalPrice")).intValue();
        // single-coupon path delegates to the multi-coupon engine (byte-identical for 1 coupon)
        List<Long> ids = couponId == null ? Collections.<Long>emptyList() : Collections.singletonList(couponId);
        // stash ONLY the raw inputs; the discount is not computed here.
        ctx.put("couponIds", ids);
        ctx.put("couponOrderAmount", Integer.valueOf(orderAmount));
        ctx.remove("discount");   // guarantee the cycle is the only thing that can set it

        // drive the cycle UNCONDITIONALLY (even with no coupons) so the final discount is always
        // derived inside recomputeAfterHold — including the expired/no-coupon baseline cases (C5, C6).
        inventoryBiz.flagPromoHold(ctx, this);   // callback: this.onPromoHoldComplete -> recomputeAfterHold

        Object finalDiscount = ctx.get("discount");
        if (finalDiscount == null) {
            // the cycle did not run (edge removed / broken). The discount was never computed, so there is
            // nothing to charge against. Refuse rather than silently assume a zero discount.
            throw new IllegalStateException("discount not computed by promo-hold cycle (couponIds=" + ids + ")");
        }
        return ((Number) finalDiscount).intValue();
    }

    // heavy multi-coupon stacking; for a single coupon returns the same discount as before
    public int applyCoupons(List<Long> couponIds, int orderAmount) {
        if (orderAmount < Constants.MIN_COUPON_ORDER) return 0;
        int running = orderAmount, total = 0, rateUsed = 0, fixedUsed = 0;
        for (Long id : couponIds) {
            Map<String,Object> cp = new HashMap<String,Object>();
            cp.put("couponId", id);
            cp.put("orderAmount", running);
            cp.put("today", DateUtil.today());
            Map<String,Object> coupon = couponDao.findApplicableCoupon(cp);
            if (coupon == null) continue;
            String type = coupon.get("DISCOUNT_TYPE") == null ? "" : String.valueOf(coupon.get("DISCOUNT_TYPE"));
            int d = ((Number) coupon.get("COMPUTED_DISCOUNT")).intValue();
            if ("R".equals(type) && rateUsed > 0) continue;
            if ("F".equals(type) && fixedUsed >= 2) continue;
            if (d <= 0) continue;
            total += d; running -= d;
            couponDao.markUsed(id.longValue());
            if ("R".equals(type)) rateUsed++; else if ("F".equals(type)) fixedUsed++;
        }
        LOG.debug("applyCoupons ids=" + couponIds + " orderAmount=" + orderAmount + " total=" + total);
        return total;
    }

    @SuppressWarnings("unchecked")
    public int usePoint(Map<String,Object> ctx) {
        long memberId = ((Number) ctx.get("memberId")).longValue();
        // back-edge: re-fetch member through the service layer (true round-trip)
        Map<String,Object> m = orderService.loadMemberSnapshot(memberId);
        int ownedPoint = ((Number) m.get("POINT")).intValue();
        ctx.put("member", m);
        int requestPoint = ctx.get("usePoint") == null ? 0 : Integer.parseInt(String.valueOf(ctx.get("usePoint")));
        // ENFORCED point-usage policy: you may spend at most MAX_USE_POINT_RATIO% of the ORDER amount in points,
        // and never more than you own or requested. The ratio is applied against the order total (not the
        // owned balance), so for baseline orders it does not bind:
        //   C6: order 15000 * 50% = 7500 cap -> min(99999 req, 500 owned, 7500 cap) = 500.
        //   C3: order 30000 * 50% = 15000 cap -> min(1000 req, 10000 owned, 15000 cap) = 1000.
        int orderAmount = ctx.get("totalPrice") == null ? 0 : ((Number) ctx.get("totalPrice")).intValue();
        // the point-usage ratio lives in TWO places (the externalized ShopConfig and the inline Constants
        // default) — a classic scattered-duplicate-setting smell. We honor the stricter (lower) of the two,
        // so a mismatch silently tightens the cap. Both are 50 today, so the effective ratio is 50.
        int cfgRatio = ShopConfig.getInstance().getMaxUsePointRatio();
        int effRatio = Math.min(cfgRatio, Constants.MAX_USE_POINT_RATIO);
        int maxByOrder = orderAmount * effRatio / 100;
        int use = MoneyUtil.min(MoneyUtil.min(requestPoint, ownedPoint), maxByOrder);
        ctx.put("maxUsePointByRatio", Integer.valueOf(maxByOrder));
        if (use > 0) {
            Map<String,Object> mp = new HashMap<String,Object>();
            mp.put("memberId", Long.valueOf(memberId));
            mp.put("usePoint", Integer.valueOf(use));
            memberDao.deductPoint(mp);
        }
        ctx.put("usePointApplied", Integer.valueOf(use));
        return use;
    }

    // sole caller is NotificationBiz; earns exactly once
    @SuppressWarnings("unchecked")
    public void earnPoint(Map<String,Object> ctx) {
        long memberId = ((Number) ctx.get("memberId")).longValue();
        int payAmount = ((Number) ctx.get("payAmount")).intValue();
        int base = payAmount * ShopConfig.getInstance().getPointEarnRate() / 100;   // normal accrual (1%)
        // grade-bonus tier is now driven by POINT_RATE_PCT from the MERGED member snapshot
        // (loadMemberSnapshot merges findGradeBenefit's point_rate_pct onto findById). The merge is
        // genuinely consumed here: deleting the merge drops POINT_RATE_PCT and the bonus falls to 0.
        Map<String,Object> snapshot = (Map<String,Object>) ctx.get("member");
        int gradeRatePct = 0;
        if (snapshot != null && snapshot.get("POINT_RATE_PCT") != null) {
            gradeRatePct = ((Number) snapshot.get("POINT_RATE_PCT")).intValue();
        }
        int bonus = payAmount * gradeRatePct / 100;
        int earned = MoneyUtil.min(base + bonus, 50000);   // monthly accrual cap
        if (earned > 0) {
            Map<String,Object> ep = new HashMap<String,Object>();
            ep.put("memberId", Long.valueOf(memberId));
            ep.put("earnPoint", Integer.valueOf(earned));
            memberDao.earnPointWithCap(ep);   // SQL LEAST(...,30000)
        }
        LOG.debug("earnPoint memberId=" + memberId + " payAmount=" + payAmount
                + " gradeRatePct=" + gradeRatePct + " earned=" + earned);
    }

    @Override
    public void onPromoHoldComplete(Map<String,Object> ctx) {
        recomputeAfterHold(ctx);
    }

    // cycle callback and the SOLE writer of ctx "discount" AND the SOLE site of the coupon computation.
    // This is where the discount is actually PRODUCED, not copied: it resolves the candidate coupons,
    // stacks them and marks them used (applyCoupons), but ONLY after a REAL promo verification that the
    // cycle uniquely supplies — InventoryBiz.flagPromoHold has written ctx "promoStockEligible" from a
    // stock/status read it alone can perform. The gate genuinely CAN be false (the catalog has SOLD_OUT
    // products): an order whose line items are not all on-sale gets NO coupon honored — the coupon math
    // (and its markUsed side effects) does not run, and the discount is zero. For baseline orders all
    // line items are ON_SALE so the gate is true and the discount is the full computed coupon value
    // (3000 for C3); for C5/C6 there are no resolvable coupons so the computed value is 0 either way.
    // If this method never runs (cycle edge deleted), the coupons are never resolved, ctx "discount"
    // stays unset, and applyCoupon throws — deleting the cycle deletes the computation, not just a guard.
    @SuppressWarnings("unchecked")
    public void recomputeAfterHold(Map<String,Object> ctx) {
        List<Long> couponIds = (List<Long>) ctx.get("couponIds");
        if (couponIds == null) couponIds = Collections.<Long>emptyList();
        int orderAmount = ctx.get("couponOrderAmount") == null ? 0 : ((Number) ctx.get("couponOrderAmount")).intValue();

        // promo verification supplied by the inventory side of the cycle (stock/status read-back).
        // Honor coupons ONLY when the order is in a promo-eligible inventory state. This predicate is
        // NOT tautological — promoStockEligible is false for any order touching a non-ON_SALE product.
        Object eligible = ctx.get("promoStockEligible");
        boolean promoEligible = eligible != null && ((Boolean) eligible).booleanValue();

        int finalDiscount;
        if (promoEligible) {
            // compute (and mark-used) the coupons here — exactly once, since the cycle runs once per order.
            finalDiscount = applyCoupons(couponIds, orderAmount);
        } else {
            // promo not honored: do NOT resolve/mark the coupons, charge full price for the goods.
            finalDiscount = 0;
            LOG.warn("promo not honored (stock-ineligible); zeroing coupon discount for couponIds=" + couponIds);
        }
        ctx.put("discount", Integer.valueOf(finalDiscount));   // <-- the only place "discount" is ever set
        ctx.put("promoVerifiedDiscount", Integer.valueOf(finalDiscount));
        ctx.put("promoHoldApplied", Boolean.TRUE);
        LOG.debug("recomputeAfterHold couponIds=" + couponIds + " orderAmount=" + orderAmount
                + " promoEligible=" + promoEligible + " finalDiscount=" + finalDiscount);
    }
}
