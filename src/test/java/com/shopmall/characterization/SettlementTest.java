package com.shopmall.characterization;

import com.shopmall.base.AbstractIntegrationTest;
import com.shopmall.service.SettlementService;
import com.shopmall.dao.SettlementDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class SettlementTest extends AbstractIntegrationTest {

    @Autowired private SettlementService settlementService;
    @Autowired private SettlementDao settlementDao;

    @Test
    public void runSettlement_singleSeller_correctAccounting() {
        placeAliceOrder();

        Map<String, Object> ctx = new HashMap<String, Object>();
        ctx.put("fromYmd", "20000101");
        ctx.put("toYmd", "99991231");

        Map<String, Object> result = settlementService.runSettlement(ctx);

        assertNotNull(result);
        assertTrue(((Number) result.get("settlementCount")).intValue() >= 1);
        assertTrue(((Number) result.get("sellerCount")).intValue() >= 1);

        // Acme Corp: gross=30000 (2*15000), rate=8%
        // commission = 30000 * 8 / 100 = 2400
        // pgFee = 30000 * 25 / 1000 = 750
        // vatWithholding = 2400 * 10 / 100 = 240
        // netPayout = 30000 - 2400 - 750 - 240 = 26610
        List<Map<String, Object>> settlements = settlementDao.findSettlements();
        assertFalse(settlements.isEmpty());

        Map<String, Object> s = settlements.get(0);
        assertEquals(30000, ((Number) s.get("GROSS_SALES")).intValue());
        assertEquals(2400, ((Number) s.get("COMMISSION_AMT")).intValue());
        assertEquals(750, ((Number) s.get("PG_FEE")).intValue());
        assertEquals(240, ((Number) s.get("VAT_WITHHOLDING")).intValue());
        assertEquals(26610, ((Number) s.get("NET_PAYOUT")).intValue());
        assertEquals("PAID", s.get("STATUS"));
    }

    @Test
    public void runSettlement_noOrders_emptyResult() {
        Map<String, Object> ctx = new HashMap<String, Object>();
        ctx.put("fromYmd", "20000101");
        ctx.put("toYmd", "99991231");

        Map<String, Object> result = settlementService.runSettlement(ctx);

        assertNotNull(result);
        assertEquals(0, ((Number) result.get("settlementCount")).intValue());
        assertEquals(0, ((Number) result.get("sellerCount")).intValue());

        List<Map<String, Object>> settlements = settlementDao.findSettlements();
        assertTrue(settlements.isEmpty());
    }
}
