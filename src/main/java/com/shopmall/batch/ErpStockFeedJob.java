package com.shopmall.batch;

import com.shopmall.biz.InventoryBiz;
import com.shopmall.dao.BatchJobLogDao;
import com.shopmall.dao.StockMovementDao;
import com.shopmall.common.util.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Nightly ERP stock-feed / replenish batch (cron 04:15). Ingests a CANNED, HARDCODED ERP stock-feed string and
 * parses it with SIMPLE STRING SCANNING (indexOf/substring) -- explicitly NO JAXB (the javax.xml.bind budget is
 * spent at 3 sites: OrderXmlExporter/AdminReportExporter/TaxInvoiceExporter; this introduces NO 4th site). Each
 * parsed item is replenished via InventoryBiz.restock (re-using the ON_SALE gate -> Inventory<->Order coupling,
 * C3) and recorded as a REPLENISH stock_movement (load-bearing -- real stock_qty mutation + ledger write). ON
 * FRESH BOOT THIS NEVER RUNS (cron 04:15) -> seeded stock_qty & products=14 untouched. Logged to batch_job_log.
 */
@Component
public class ErpStockFeedJob {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(ErpStockFeedJob.class);
    private static final String JOB_NAME = "ERP_STOCK_FEED";   // C6 magic job key
    private static final String SOURCE = "ERP";                // C6 neutral/fictional feed source name

    // canned ERP feed (hardcoded; NO file/network). optionId/productId match seeded options for the replenish gate.
    private static final String ERP_FEED =
            "<stockFeed>"
          + "<item optionId=\"1\" productId=\"1\" qty=\"5\"/>"
          + "<item optionId=\"2\" productId=\"1\" qty=\"3\"/>"
          + "<item optionId=\"3\" productId=\"2\" qty=\"7\"/>"
          + "</stockFeed>";

    @Autowired private InventoryBiz inventoryBiz;
    @Autowired private StockMovementDao stockMovementDao;
    @Autowired private BatchJobLogDao batchJobLogDao;

    public Map<String, Object> run() {
        LOG.info(JOB_NAME + " start");
        int applied = 0;
        String status = "OK";
        try {
            List<Map<String, Object>> items = parseFeed(ERP_FEED);   // simple string parse, NO JAXB
            for (Map<String, Object> item : items) {
                // replenish via the existing ON_SALE-gated InventoryBiz.restock (Inventory<->Order coupling, C3)
                List<Map<String, Object>> lineItems = new ArrayList<Map<String, Object>>();
                lineItems.add(item);
                Map<String, Object> ctx = new HashMap<String, Object>();
                ctx.put("lineItems", lineItems);
                inventoryBiz.restock(ctx);   // real stock_qty mutation (load-bearing)

                Map<String, Object> mv = new HashMap<String, Object>();
                mv.put("optionId", item.get("optionId"));
                mv.put("qty", item.get("qty"));
                mv.put("movementType", "REPLENISH");   // C6 magic movement_type
                mv.put("source", SOURCE);
                mv.put("createdAt", DateUtil.today());
                stockMovementDao.insertMovement(mv);   // ledger write (load-bearing)
                applied++;
            }
        } catch (Exception e) {
            LOG.error(JOB_NAME + " failed", e);
            status = "ERR";
        }
        Map<String, Object> result = log(status, "itemsApplied=" + applied);
        LOG.info(JOB_NAME + " done applied=" + applied + " status=" + status);
        return result;
    }

    // SIMPLE STRING PARSE (NO JAXB): scan for each <item ... /> and pull the three attributes. Deliberately
    // naive (legacy ad-hoc parsing). Returns lineItems with optionId/productId(Long) + qty(Integer).
    private List<Map<String, Object>> parseFeed(String xml) {
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        int idx = 0;
        while (true) {
            int s = xml.indexOf("<item", idx);
            if (s < 0) break;
            int e = xml.indexOf("/>", s);
            if (e < 0) break;
            String tag = xml.substring(s, e);
            Map<String, Object> item = new HashMap<String, Object>();
            item.put("optionId", Long.valueOf(attr(tag, "optionId")));
            item.put("productId", Long.valueOf(attr(tag, "productId")));
            item.put("qty", Integer.valueOf((int) attr(tag, "qty")));
            items.add(item);
            idx = e + 2;
        }
        return items;
    }

    // pull a numeric attribute value: attrName="123"
    private long attr(String tag, String name) {
        String needle = name + "=\"";
        int s = tag.indexOf(needle);
        if (s < 0) return 0L;
        s += needle.length();
        int e = tag.indexOf('"', s);
        if (e < 0) return 0L;
        try { return Long.parseLong(tag.substring(s, e).trim()); } catch (NumberFormatException ex) { return 0L; }
    }

    private Map<String, Object> log(String status, String detail) {
        Map<String, Object> row = new HashMap<String, Object>();
        row.put("jobName", JOB_NAME);
        row.put("status", status);
        row.put("startedAt", DateUtil.today());
        row.put("detail", detail);
        batchJobLogDao.insertJobLog(row);
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("jobName", JOB_NAME);
        result.put("status", status);
        result.put("detail", detail);
        return result;
    }
}
