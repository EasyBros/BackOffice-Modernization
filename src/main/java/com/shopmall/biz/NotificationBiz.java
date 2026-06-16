package com.shopmall.biz;

import com.shopmall.dao.OrderDao;
import com.shopmall.pg.MockPaymentGateway;
import com.shopmall.batch.NotificationDispatcher;
import com.shopmall.common.util.DateUtil;
import com.shopmall.common.util.OrderXmlExporter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class NotificationBiz {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(NotificationBiz.class);

    @Autowired private OrderDao orderDao;
    @Autowired private MockPaymentGateway paymentGateway;
    @Autowired private OrderBiz orderBiz;   // Biz -> Biz
    @Autowired private NotificationDispatcher dispatcher;   // Phase 5: fan-out to the dispatch hub (C7)

    // called by OrderServiceImpl after order persist, INSIDE the same transaction
    public void notifyPaid(Map<String,Object> ctx) {
        try {
            String xml = OrderXmlExporter.toXml(ctx);   // static util
            String ts = DateUtil.nowTs();

            // SECOND in-transaction external-ish call (receipt confirmation).
            // Now CONSUMED: uses the real payAmount and its tid feeds the audit + notification payloads.
            // The order's totalPrice (= payAmount) is already persisted; this neither re-charges nor
            // re-earns (earnPoint still runs exactly once below) -> baseline totals unchanged.
            int payAmount = ctx.get("payAmount") == null ? 0 : ((Number) ctx.get("payAmount")).intValue();
            Map<String,Object> receiptResult = paymentGateway.pay(payAmount, "NOTIFY-RECEIPT");
            String receiptTid = String.valueOf(receiptResult.get("tid"));

            Map<String,Object> a = new HashMap<String,Object>();
            a.put("memberId", ctx.get("memberId"));
            a.put("orderDate", ctx.get("orderDate"));
            a.put("payload", "AUDIT " + xml + " receiptTid=" + receiptTid);
            a.put("createdAt", DateUtil.today());
            orderDao.insertAudit(a);

            Map<String,Object> n = new HashMap<String,Object>();
            n.put("memberId", ctx.get("memberId"));
            n.put("orderDate", ctx.get("orderDate"));
            n.put("payload", "receipt ts=" + ts + " tid=" + receiptTid);
            n.put("createdAt", DateUtil.today());
            orderDao.insertNotification(n);

            // sole caller of earnPoint (earn exactly once)
            orderBiz.earnPoint(ctx);
        } catch (Exception e) {
            LOG.error("notifyPaid failed", e);
        }
    }

    // Phase 2 (B): LEAN re-entry for the Q&A "answer" op. Persists ONE PUSH row in order_audit and NOTHING
    // else -- it deliberately does NOT call paymentGateway.pay or orderBiz.earnPoint (so no re-charge / no
    // re-earn -> baseline totals untouched). The Q&A answer flow re-enters this notification component
    // (a genuine cross-domain re-entry, C3/C4); deleting this edge means no PUSH row is persisted on answer.
    // ctx carries: memberId, orderDate(yyyyMMdd), payload(String).
    public void notifyQnaAnswered(Map<String,Object> ctx) {
        try {
            Map<String,Object> n = new HashMap<String,Object>();
            n.put("memberId", ctx.get("memberId"));
            n.put("orderDate", ctx.get("orderDate"));
            n.put("payload", ctx.get("payload"));
            n.put("createdAt", DateUtil.today());
            orderDao.insertNotification(n);   // channel 'PUSH' (Order.insertNotification)
            LOG.info("notifyQnaAnswered persisted PUSH row memberId=" + ctx.get("memberId"));
        } catch (Exception e) {
            LOG.error("notifyQnaAnswered failed", e);
        }
    }

    // Phase 4: LEAN commission side-write (mirror of notifyQnaAnswered). Persists ONE 'AUDIT' row into
    // order_audit whose payload starts with 'COMMISSION', encoding the per-order seller-commission total that
    // placeOrder stashed at checkout. It deliberately does NOT call paymentGateway.pay or orderBiz.earnPoint
    // (so NO re-charge / NO re-earn -> the 4 baseline order totals are byte-identical). This is the PRODUCER
    // side of the producer->consumer link: SettlementServiceImpl later reads these AUDIT rows
    // (Settlement.commissionAuditCount) so a value produced at checkout is genuinely consumed by settlement.
    // ctx carries: memberId, orderDate(yyyyMMdd), orderId, commissionTotal, lineItems(each with sellerCommission).
    public void notifyCommission(Map<String,Object> ctx) {
        try {
            int commissionTotal = ctx.get("commissionTotal") == null ? 0
                    : ((Number) ctx.get("commissionTotal")).intValue();
            StringBuilder lineDetail = new StringBuilder();
            Object liObj = ctx.get("lineItems");
            if (liObj instanceof java.util.List) {
                for (Object o : (java.util.List<?>) liObj) {
                    Map<String,Object> li = (Map<String,Object>) o;
                    Object oc = li.get("sellerCommission");
                    lineDetail.append(li.get("optionId")).append(":")
                              .append(oc == null ? 0 : oc).append(",");
                }
            }
            Map<String,Object> a = new HashMap<String,Object>();
            a.put("memberId", ctx.get("memberId"));
            a.put("orderDate", ctx.get("orderDate"));
            a.put("payload", "COMMISSION orderId=" + ctx.get("orderId") + " total=" + commissionTotal
                    + " lines=[" + lineDetail.toString() + "]");
            a.put("createdAt", DateUtil.today());
            orderDao.insertAudit(a);   // channel 'AUDIT' (Order.insertAudit) -- consumed by settlement
            LOG.info("notifyCommission persisted AUDIT row orderId=" + ctx.get("orderId")
                    + " commissionTotal=" + commissionTotal);
        } catch (Exception e) {
            LOG.error("notifyCommission failed", e);
        }
    }

    // Phase 5: delegate to the NotificationDispatcher hub (C7). This is the fan-out entry the batch/alert paths
    // call; it amplifies the in-process external-ish call surface (C1/C3) without touching the 3 byte-identical
    // methods above. ctx carries channel/target/payload; the hub persists a notification_log row and returns
    // SENT/FAILED. Deleting this delegation (or the dispatcher edge) breaks the alert / dead-letter pipeline.
    public String dispatch(Map<String,Object> ctx) {
        try {
            return dispatcher.dispatch(ctx);   // hub fan-out -> notification_log (load-bearing)
        } catch (Exception e) {
            LOG.error("dispatch failed", e);
            return "FAILED";
        }
    }
}
