package com.shopmall.biz;

import com.shopmall.dao.SettlementDao;
import com.shopmall.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Settlement business component participating in a Biz <-> Service cycle with OrderService (mirror of
 * OrderBiz <-> InventoryBiz / OrderBiz's back-edge into OrderService). loadSnapshots receives the SAME ctx Map
 * that SettlementServiceImpl.runSettlement threads, and fills it with the two snapshots the god-service needs:
 *   1. grossRows: per-seller gross aggregation over PAID orders in [fromYmd,toYmd] (SettlementDao.grossBySeller).
 *   2. orderSnapshots: PAID order headers+items loaded BACK through the service layer (orderService.getOrderDetail
 *      for each paidOrderId the service supplied in ctx) -- a genuine round-trip, not a DAO shortcut.
 * LOAD-BEARING CYCLE: deleting this edge (this method / the orderService back-call) leaves ctx "grossRows" and
 * "orderSnapshots" unset, and runSettlement throws IllegalStateException rather than persisting empty lines.
 */
@Component
public class SettlementBiz {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(SettlementBiz.class);

    @Autowired private OrderService orderService;       // back-edge into the service layer (the cycle)
    @Autowired private SettlementDao settlementDao;

    // ctx is the SAME Map threaded from SettlementServiceImpl.runSettlement.
    // IN keys: fromYmd, toYmd, minGross, sellerId(nullable), paidOrderIds(List<Long>).
    // OUT keys (PUT here): grossRows(List<Map> UPPERCASE), orderSnapshots(List<Map> order headers w/ items).
    @SuppressWarnings("unchecked")
    public void loadSnapshots(Map<String, Object> ctx) {
        String fromYmd = String.valueOf(ctx.get("fromYmd"));
        String toYmd = String.valueOf(ctx.get("toYmd"));

        // (1) per-seller gross aggregation (DAO; C2 SQL).
        Map<String, Object> gp = new java.util.HashMap<String, Object>();
        gp.put("fromYmd", fromYmd);
        gp.put("toYmd", toYmd);
        gp.put("minGross", ctx.get("minGross") == null ? Integer.valueOf(0) : ctx.get("minGross"));
        gp.put("sellerId", ctx.get("sellerId"));   // nullable -> grossBySeller's <isNotNull> skips the filter
        List<Map<String, Object>> grossRows = settlementDao.grossBySeller(gp);
        ctx.put("grossRows", grossRows);

        // (2) BACK-EDGE: load each PAID order's header+items THROUGH the service layer (true round-trip).
        List<Long> paidOrderIds = (List<Long>) ctx.get("paidOrderIds");
        List<Map<String, Object>> orderSnapshots = new ArrayList<Map<String, Object>>();
        if (paidOrderIds != null) {
            for (Long oid : paidOrderIds) {
                Map<String, Object> detail = orderService.getOrderDetail(oid.longValue());   // service back-edge
                if (detail != null) orderSnapshots.add(detail);
            }
        }
        ctx.put("orderSnapshots", orderSnapshots);
        LOG.debug("loadSnapshots fromYmd=" + fromYmd + " toYmd=" + toYmd
                + " grossRows=" + (grossRows == null ? 0 : grossRows.size())
                + " orderSnapshots=" + orderSnapshots.size());
    }
}
