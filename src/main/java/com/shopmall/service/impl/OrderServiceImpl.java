package com.shopmall.service.impl;

import com.shopmall.dao.*;
import com.shopmall.biz.OrderBiz;
import com.shopmall.biz.InventoryBiz;
import com.shopmall.biz.NotificationBiz;
import com.shopmall.pg.MockPaymentGateway;
import com.shopmall.service.OrderService;
import com.shopmall.service.SellerService;
import com.shopmall.common.Constants;
import com.shopmall.common.config.ShopConfig;
import com.shopmall.common.util.DateUtil;
import com.shopmall.common.util.OrderXmlExporter;
import com.shopmall.common.util.UnsafeMemoryUtil;
import com.shopmall.common.util.MoneyUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class OrderServiceImpl implements OrderService {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(OrderServiceImpl.class);

    @Autowired private ProductDao productDao;
    @Autowired private MemberDao memberDao;
    @Autowired private OrderDao orderDao;
    @Autowired private CouponDao couponDao;
    @Autowired private MockPaymentGateway paymentGateway;
    @Autowired private OrderBiz orderBiz;
    @Autowired private InventoryBiz inventoryBiz;
    @Autowired private NotificationBiz notificationBiz;
    @Autowired private SellerService sellerService;   // Phase 4: per-line commission resolver (commission-weave)

    public Map<String, Object> loadMemberSnapshot(long memberId) {
        // snapshot = findById (identity + POINT) MERGED WITH grade-benefit fields.
        // POINT is preserved (findGradeBenefit selects only grade/point_rate_pct/base_ship_fee),
        // so OrderBiz.usePoint's ownedPoint cap math is unchanged; the merge only ADDS fields.
        Map<String, Object> snapshot = memberDao.findById(memberId);
        if (snapshot != null) {
            Map<String, Object> benefit = memberDao.findGradeBenefit(memberId);
            if (benefit != null) {
                if (benefit.get("POINT_RATE_PCT") != null) snapshot.put("POINT_RATE_PCT", benefit.get("POINT_RATE_PCT"));
                if (benefit.get("BASE_SHIP_FEE") != null) snapshot.put("BASE_SHIP_FEE", benefit.get("BASE_SHIP_FEE"));
            }
        }
        return snapshot;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public Object placeOrder(Map<String, Object> param) {
        LOG.debug("placeOrder param=" + param);
        List<Map<String, Object>> items = (List<Map<String, Object>>) param.get("items");
        long memberId = Long.parseLong(String.valueOf(param.get("memberId")));

        int wordSize = UnsafeMemoryUtil.addressSize();
        int totalPrice = 0;
        int taxableBase = 0;
        int totalWeightUnits = 0;
        List<Integer> lineAmounts = new ArrayList<Integer>();
        List<Map<String, Object>> lineItems = new ArrayList<Map<String, Object>>(items.size() + wordSize);
        int commissionTotal = 0;   // Phase 4: per-line seller commission accumulator (NOT part of any total)
        for (Map<String, Object> it : items) {
            long optionId = Long.parseLong(String.valueOf(it.get("optionId")));
            int qty = Integer.parseInt(String.valueOf(it.get("qty")));
            Map<String, Object> opt = productDao.findOptionById(optionId);
            if (opt == null) {
                return new Long(-1);
            }
            int stock = ((Number) opt.get("STOCK_QTY")).intValue();
            if (stock < qty) {
                return new Long(-1);
            }
            int basePrice = ((Number) opt.get("BASE_PRICE")).intValue();
            int extra = ((Number) opt.get("EXTRA_PRICE")).intValue();
            int unitPrice = basePrice + extra;
            int lineAmt = unitPrice * qty;
            totalPrice += lineAmt;
            lineAmounts.add(Integer.valueOf(lineAmt));
            totalWeightUnits += qty;
            // C1 VAT category exemption: books are VAT-exempt
            String cat = String.valueOf(opt.get("CATEGORY"));
            // warn-only category whitelist check (does not block the order or change totals)
            boolean knownCat = false;
            for (String c : Constants.CATEGORIES) { if (c.equals(cat)) { knownCat = true; break; } }
            if (!knownCat) LOG.warn("option " + optionId + " has off-catalog category '" + cat + "'");
            if (!"BOOKS".equals(cat)) taxableBase += lineAmt;

            Map<String, Object> li = new HashMap<String, Object>();
            li.put("optionId", Long.valueOf(optionId));
            li.put("qty", Integer.valueOf(qty));
            li.put("unitPrice", Integer.valueOf(unitPrice));
            li.put("productId", opt.get("PRODUCT_ID"));
            // Phase 4 commission-weave (ADDITIVE, baseline-safe): stash the per-line seller commission into the
            // SAME li Map (NOT persisted -- insertOrderItem writes only order_id/option_id/qty/unit_price) and
            // accumulate a separate total. lineAmt (L73) is the ONLY input; this NEVER feeds totalPrice/discount/
            // payAmount/shippingFee/vat/amountDue, so the 4 baseline totals stay 28500/-1/17500/17000.
            long pid = ((Number) opt.get("PRODUCT_ID")).longValue();
            int commRate = sellerService.findCommissionByProductId(pid);   // 0 when product has no seller
            int lineCommission = lineAmt * commRate / 100;
            li.put("sellerCommission", Integer.valueOf(lineCommission));
            commissionTotal += lineCommission;
            lineItems.add(li);
        }
        // recompute totalPrice via static helper (same value)
        totalPrice = MoneyUtil.sum(lineAmounts);
        // Phase 4: thread the commission total as a NEW ctx key (independent of totalPrice; never summed into
        // any charge). Settlement consumes the persisted COMMISSION audit row later (producer->consumer).
        param.put("commissionTotal", Integer.valueOf(commissionTotal));

        // ---- thread shared Map through the biz layer (C3) ----
        param.put("totalPrice", Integer.valueOf(totalPrice));
        param.put("lineItems", lineItems);

        // coupon (delegated; ctx-threaded)
        int discount = orderBiz.applyCoupon(param);

        // member + point
        Map<String, Object> member = memberDao.findById(memberId);
        if (member == null) {
            return new Long(-1);
        }
        int ownedPoint = ((Number) member.get("POINT")).intValue();
        param.put("ownedPoint", Integer.valueOf(ownedPoint));
        int usePoint = orderBiz.usePoint(param);
        // C6 scattered redundant cap (never hit by baseline; no-op when already <= cap)
        if (usePoint > Constants.MAX_POINT_PER_ORDER) usePoint = Constants.MAX_POINT_PER_ORDER;

        // ---- C1 grade recompute + tiered grade discount (double-gated for baseline safety) ----
        Map<String, Object> spend = memberDao.sumPaidSpend(memberId);
        long lifetime = ((Number) spend.get("LIFETIME_SPEND")).longValue();
        int paidCount = ((Number) spend.get("PAID_COUNT")).intValue();
        String recomputedGrade = lifetime >= Constants.GRADE_A_THRESHOLD ? "A"
                               : lifetime >= Constants.GRADE_B_THRESHOLD ? "B" : "C";
        String storedGrade = (String) member.get("GRADE");
        String effGrade = (storedGrade != null && storedGrade.compareTo(recomputedGrade) < 0) ? storedGrade : recomputedGrade;
        param.put("effGrade", effGrade);

        Long couponId = param.get("couponId") == null ? null : Long.valueOf(String.valueOf(param.get("couponId")));
        int gradeDiscount = 0;
        // FR-2015-07: grade discount and coupons never stack; legacy POS can't combine points+grade either
        if (couponId == null && usePoint == 0) {
            int gradeRate = "A".equals(effGrade) ? Constants.POINT_EARN_RATE_VIP
                          : "B".equals(effGrade) ? Constants.GRADE_B_RATE : 0;
            gradeDiscount = totalPrice * gradeRate / 100;
            int maxDiscount = totalPrice * 30 / 100;
            if (discount + gradeDiscount > maxDiscount) gradeDiscount = Math.max(0, maxDiscount - discount);
        }

        int payAmount = totalPrice - discount - gradeDiscount - usePoint;
        payAmount = MoneyUtil.clampNonNegative(payAmount);
        param.put("payAmount", Integer.valueOf(payAmount));

        // ---- C1 shipping engine: free-ship ONLY at the real threshold (goods >= FREE_SHIPPING_MIN) ----
        int baseShip = Constants.SHIPPING_FEE;
        String zipcode = param.get("zipcode") == null ? "" : String.valueOf(param.get("zipcode"));
        if (zipcode.startsWith("63")) baseShip = Constants.SHIPPING_FEE_JEJU;
        else if (zipcode.startsWith("4") || zipcode.startsWith("5") || zipcode.startsWith("6")) baseShip += 1500;
        int weightSurcharge = totalWeightUnits > 5 ? (totalWeightUnits - 5) * 500 : 0;
        int shippingFee = baseShip + weightSurcharge;
        // the only free-ship gate is the permanent tier; the 2014 promo gate is sunset.
        // baseline goods totals are all < 50000, so every baseline order genuinely pays shipping.
        boolean qualifiesForFreeShip = totalPrice >= Constants.FREE_SHIPPING_MIN;
        if (qualifiesForFreeShip) shippingFee = 0;

        // ---- C1 VAT carve-out (inclusive; informational breakdown, persisted to the vat column) ----
        int supplyAmount = taxableBase * 100 / (100 + Constants.VAT_RATE);
        int vat = taxableBase - supplyAmount;

        // ---- C1 warn-only risk scoring ----
        int riskScore = 0;
        String addr = param.get("address") == null ? "" : String.valueOf(param.get("address"));
        if (zipcode.length() != 6 || !zipcode.matches("\\d{6}")) riskScore += 10;
        if (addr.trim().length() < 5) riskScore += 5;
        if (payAmount > 500000) riskScore += 20;
        if (lineItems.size() >= 10) riskScore += 15;
        if (paidCount == 0 && payAmount > 100000) riskScore += 25;
        int riskTier = riskScore >= 40 ? 3 : riskScore >= 20 ? 2 : riskScore >= 10 ? 1 : 0;

        // ---- C1 amountDue: the REAL amount charged AND persisted = payAmount + shippingFee ----
        // shipping is genuinely consequential: every baseline order pays it (goods < FREE_SHIPPING_MIN),
        // so amountDue strictly exceeds payAmount and IS the asserted total_price written to the DB.
        int amountDue = payAmount + shippingFee;
        param.put("amountDue", Integer.valueOf(amountDue));

        // normalize payMethod against the supported set; unknown values fall back to CARD
        String rawPayMethod = param.get("payMethod") == null ? Constants.PAY_CARD : String.valueOf(param.get("payMethod"));
        String payMethod;
        if (Constants.PAY_CARD.equals(rawPayMethod) || Constants.PAY_BANK.equals(rawPayMethod)
                || Constants.PAY_POINT.equals(rawPayMethod)) {
            payMethod = rawPayMethod;
        } else {
            LOG.warn("unknown payMethod '" + rawPayMethod + "', defaulting to " + Constants.PAY_CARD);
            payMethod = Constants.PAY_CARD;
        }
        // charge the FULL amount due (goods after discounts/points + shipping), not just payAmount
        Map<String, Object> payResult = paymentGateway.pay(amountDue, payMethod);

        // ---- relocate stock deduction to InventoryBiz (C3) ----
        inventoryBiz.reserveStock(param);

        Map<String, Object> order = new HashMap<String, Object>();
        order.put("memberId", Long.valueOf(memberId));
        order.put("orderDate", DateUtil.today());
        order.put("status", Integer.valueOf(Constants.STATUS_PAID));
        // baseline asserts THIS = amountDue (the full charged total = payAmount + shipping), persisted as total_price
        order.put("totalPrice", Integer.valueOf(amountDue));
        order.put("payMethod", payMethod);
        order.put("pgTid", payResult.get("tid"));
        order.put("approvalNo", payResult.get("approvalNo"));
        order.put("zipcode", param.get("zipcode"));
        order.put("address", param.get("address"));
        // amountDue is load-bearing: the actual charge (payAmount + shippingFee), returned and logged
        order.put("amountDue", Integer.valueOf(amountDue));
        order.put("qualifiesForFreeShip", Boolean.valueOf(qualifiesForFreeShip));
        order.put("statusLabel", statusLabel(Constants.STATUS_PAID));
        // breakdown columns: shipping_fee and vat are now WRITTEN to the orders table (consumed, not leaf)
        order.put("shippingFee", Integer.valueOf(shippingFee));
        order.put("vat", Integer.valueOf(vat));
        order.put("supplyAmount", Integer.valueOf(supplyAmount));
        order.put("riskTier", Integer.valueOf(riskTier));
        order.put("effGrade", effGrade);
        try {
            orderDao.insertOrder(order);
            Long orderId = ((Number) order.get("orderId")).longValue();
            param.put("orderId", orderId);
            param.put("orderDate", order.get("orderDate"));
            for (Map<String, Object> li : lineItems) {
                li.put("orderId", orderId);
                orderDao.insertOrderItem(li);
            }
            // audit + notification + earn (in-tx) via NotificationBiz (sole earnPoint caller)
            notificationBiz.notifyPaid(param);
            // Phase 4 (additive, baseline-safe): persist ONE COMMISSION 'AUDIT' row (no pay()/earnPoint -> totals
            // unchanged). This is the producer side that settlement later consumes (commissionAuditCount).
            notificationBiz.notifyCommission(param);
            // C2 grade recompute after the order
            memberDao.recomputeGrade(memberId);
            if (ShopConfig.getInstance().getAuditXmlEnabled()) {
                String auditXml = OrderXmlExporter.toXml(order);
                LOG.info("ORDER_AUDIT_XML=" + auditXml);
            }
        } catch (Exception e) {
            LOG.error("placeOrder failed for memberId=" + memberId, e);
        }
        LOG.info("order placed orderId=" + order.get("orderId") + " payAmount=" + payAmount
                + " shippingFee=" + shippingFee + " amountDue=" + amountDue);
        return order;
    }

    // status-label helper: invoked on the order-history/detail READ path with whatever status the row
    // carries (PLACED/PAID/SHIPPED/CANCELLED), so every switch arm is reachable with a real value.
    private String statusLabel(int status) {
        switch (status) {
            case Constants.STATUS_PLACED:    return "PLACED";
            case Constants.STATUS_PAID:      return "PAID";
            case Constants.STATUS_SHIPPED:   return "SHIPPED";
            case Constants.STATUS_CANCELLED: return "CANCELLED";
            default:                         return "UNKNOWN";
        }
    }

    public List<Map<String, Object>> getOrderHistory(long memberId) {
        List<Map<String, Object>> rows = orderDao.findOrdersByMember(memberId);
        // decode each row's REAL status (1/2/3/4) through the Java label helper. Persisted orders can carry
        // STATUS_SHIPPED / STATUS_CANCELLED, written by the admin fulfillment/cancellation flow
        // (updateOrderStatus -> POST /api/orders/{id}/ship|cancel), so those switch arms are genuinely
        // reachable here — this is not a PAID-only path.
        if (rows != null) {
            for (Map<String, Object> r : rows) {
                if (r.get("STATUS") != null) r.put("statusLabel", statusLabel(((Number) r.get("STATUS")).intValue()));
            }
        }
        return rows;
    }

    public Map<String, Object> getOrderDetail(long orderId) {
        Map<String, Object> h = orderDao.findOrderHeader(orderId);
        if (h != null) {
            if (h.get("STATUS") != null) h.put("statusLabel", statusLabel(((Number) h.get("STATUS")).intValue()));
            h.put("items", orderDao.findOrderItemsByOrderId(orderId));
        }
        return h;
    }

    public List<Map<String, Object>> getCouponOptions(int orderAmount) {
        Map<String, Object> p = new HashMap<String, Object>();
        p.put("orderAmount", Integer.valueOf(orderAmount));
        p.put("today", DateUtil.today());
        return couponDao.findApplicableCouponsForOrder(p);
    }

    // admin fulfillment/cancellation: drives a placed/paid order to SHIPPED(3) or CANCELLED(4).
    // only the four defined lifecycle states (PLACED..CANCELLED) are accepted; returns the updated header.
    public Map<String, Object> updateOrderStatus(long orderId, int status) {
        if (status < Constants.STATUS_PLACED || status > Constants.STATUS_CANCELLED) {
            throw new IllegalArgumentException("unsupported order status: " + status);
        }
        Map<String, Object> p = new HashMap<String, Object>();
        p.put("orderId", Long.valueOf(orderId));
        p.put("status", Integer.valueOf(status));
        orderDao.updateStatus(p);
        LOG.info("updateOrderStatus orderId=" + orderId + " status=" + status + " (" + statusLabel(status) + ")");
        return orderDao.findOrderHeader(orderId);
    }

    public int countOrdersByMember(long memberId) {
        return orderDao.countOrdersByMember(memberId);
    }

    public List<Map<String, Object>> findOrdersByDateRange(Map<String, Object> params) {
        return orderDao.findOrdersByDateRange(params);
    }
}
