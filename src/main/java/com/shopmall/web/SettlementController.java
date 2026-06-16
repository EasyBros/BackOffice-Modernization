package com.shopmall.web;

import com.shopmall.common.util.TaxInvoiceExporter;
import com.shopmall.common.util.ValidationUtil;
import com.shopmall.service.SellerService;
import com.shopmall.service.SettlementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Settlement admin controller (C4: lives in com.shopmall.web, OUTSIDE the service.impl tx pointcut, so it only
 * guards + orchestrates; the atomic payout+persist happens inside SettlementServiceImpl's REQUIRED tx). Guards
 * /admin/settlement/** with the same in-handler HttpSession check as AdminController (NO Spring Security). The
 * invoice.xml endpoint is the only method-level @ResponseBody (Spring 3.2: no class-level @ResponseBody) and is
 * the load-bearing route through the 3rd/FINAL JAXB site (TaxInvoiceExporter).
 */
@Controller
public class SettlementController {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(SettlementController.class);

    @Autowired private SettlementService settlementService;
    @Autowired private SellerService sellerService;

    // ---- guard helper (mirror of AdminController.authed) ----
    private boolean authed(HttpSession session) {
        return session.getAttribute("adminUser") != null;
    }

    // ===== list + seller/commission panel + run form =====
    @RequestMapping(value = "/admin/settlement", method = RequestMethod.GET)
    public String list(Model model, HttpSession session) {
        if (!authed(session)) return "redirect:/admin/login";
        model.addAttribute("settlements", settlementService.listSettlements());
        model.addAttribute("sellers", sellerService.getAllSellers());
        model.addAttribute("today", com.shopmall.common.util.DateUtil.today());
        model.addAttribute("navTab", "settlement");
        return "admin/settlementList";
    }

    // ===== run the god-service (on-demand). REQUIRED tx happens inside SettlementServiceImpl. =====
    @RequestMapping(value = "/admin/settlement/run", method = RequestMethod.POST)
    public String run(@RequestParam(value = "from", required = false) String from,
                      @RequestParam(value = "to", required = false) String to,
                      @RequestParam(value = "sellerId", required = false) String sellerId,
                      HttpSession session) {
        if (!authed(session)) return "redirect:/admin/login";
        Map<String, Object> ctx = new HashMap<String, Object>();
        ctx.put("fromYmd", ValidationUtil.isBlank(from) ? "20000101" : from);
        ctx.put("toYmd", ValidationUtil.isBlank(to) ? "99991231" : to);
        if (!ValidationUtil.isBlank(sellerId)) {
            ctx.put("sellerId", Long.valueOf(ValidationUtil.toLong(sellerId)));   // nullable filter
        }
        Map<String, Object> result = settlementService.runSettlement(ctx);   // C1 god-service, REQUIRED tx
        LOG.info("settlement run result=" + result);
        return "redirect:/admin/settlement";
    }

    // ===== detail: header + settlement_line =====
    @RequestMapping(value = "/admin/settlement/{id}", method = RequestMethod.GET)
    public String detail(@PathVariable("id") long id, Model model, HttpSession session) {
        if (!authed(session)) return "redirect:/admin/login";
        model.addAttribute("settlement", settlementService.getSettlement(id));
        model.addAttribute("lines", settlementService.getSettlementLines(id));
        model.addAttribute("navTab", "settlement");
        return "admin/settlementDetail";
    }

    // ===== JAXB site3/FINAL: tax invoice XML for a settlement =====
    @RequestMapping(value = "/admin/settlement/{id}/invoice.xml", method = RequestMethod.GET,
                    produces = "application/xml;charset=UTF-8")
    @ResponseBody
    public String invoiceXml(@PathVariable("id") long id, HttpSession session) {
        if (!authed(session)) return "<error>unauthorized</error>";
        Map<String, Object> settlement = settlementService.getSettlement(id);
        List<Map<String, Object>> lines = settlementService.getSettlementLines(id);
        return TaxInvoiceExporter.toXml(settlement, lines);   // load-bearing: really goes through the JAXB site
    }
}
