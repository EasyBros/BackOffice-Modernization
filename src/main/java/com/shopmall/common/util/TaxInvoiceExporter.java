package com.shopmall.common.util;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.Marshaller;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Phase 4 tax-invoice (세금계산서) XML exporter. This is the THIRD and FINAL javax.xml.bind JAXB site in the
 * program (OrderXmlExporter = site1, AdminReportExporter = site2). It copies AdminReportExporter's explicit
 * @XmlRootElement DTO + JAXBContext + Marshaller variant (NOT the JAXB.marshal convenience facade): javax.xml.bind
 * ships inside JDK8 (build PASSES) but was removed in JDK11/17 (build would FAIL to compile this class) -- the
 * intentional version trap (C7). The JAXB BUDGET IS NOW SPENT: do NOT add any more javax.xml.bind anywhere.
 * Marshals to an in-memory String only; NO file writes. Maps the UPPERCASE HashMap keys of the settlement header
 * (SELLER_NAME/BIZ_REG_NO/PERIOD_FROM/PERIOD_TO/GROSS_SALES/COMMISSION_AMT/VAT_WITHHOLDING/NET_PAYOUT/PAYOUT_TID)
 * and settlement_line rows (ORDER_ID/LINE_GROSS/LINE_COMMISSION) onto the DTO.
 */
public final class TaxInvoiceExporter {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(TaxInvoiceExporter.class);

    private TaxInvoiceExporter() {}

    public static String toXml(Map<String, Object> settlement, List<Map<String, Object>> lines) {
        TaxInvoice inv = new TaxInvoice();
        if (settlement != null) {
            inv.supplierName = strOf(settlement.get("SELLER_NAME"));
            inv.supplierBizRegNo = strOf(settlement.get("BIZ_REG_NO"));   // may be null (header has no biz_reg_no)
            inv.periodFrom = strOf(settlement.get("PERIOD_FROM"));
            inv.periodTo = strOf(settlement.get("PERIOD_TO"));
            inv.grossAmount = strOf(settlement.get("GROSS_SALES"));
            inv.commissionAmount = strOf(settlement.get("COMMISSION_AMT"));
            inv.vatWithholding = strOf(settlement.get("VAT_WITHHOLDING"));
            inv.netPayout = strOf(settlement.get("NET_PAYOUT"));
            inv.payoutTid = strOf(settlement.get("PAYOUT_TID"));
        }
        inv.lines = new ArrayList<InvoiceLine>();
        if (lines != null) {
            for (Map<String, Object> r : lines) {
                InvoiceLine line = new InvoiceLine();
                line.orderId = strOf(r.get("ORDER_ID"));
                line.lineGross = strOf(r.get("LINE_GROSS"));
                line.lineCommission = strOf(r.get("LINE_COMMISSION"));
                inv.lines.add(line);
            }
        }
        try {
            JAXBContext ctx = JAXBContext.newInstance(TaxInvoice.class);
            Marshaller m = ctx.createMarshaller();
            m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
            StringWriter sw = new StringWriter();
            m.marshal(inv, sw);
            return sw.toString();
        } catch (Exception e) {
            LOG.error("TaxInvoiceExporter.toXml failed", e);
            return "<taxInvoice/>";
        }
    }

    private static String strOf(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    @XmlRootElement(name = "taxInvoice")
    @XmlAccessorType(XmlAccessType.NONE)
    public static class TaxInvoice {
        public String supplierName;
        public String supplierBizRegNo;
        public String periodFrom;
        public String periodTo;
        public String grossAmount;
        public String commissionAmount;
        public String vatWithholding;
        public String netPayout;
        public String payoutTid;
        public List<InvoiceLine> lines;

        @XmlElement public String getSupplierName() { return supplierName; }
        public void setSupplierName(String v) { this.supplierName = v; }
        @XmlElement public String getSupplierBizRegNo() { return supplierBizRegNo; }
        public void setSupplierBizRegNo(String v) { this.supplierBizRegNo = v; }
        @XmlElement public String getPeriodFrom() { return periodFrom; }
        public void setPeriodFrom(String v) { this.periodFrom = v; }
        @XmlElement public String getPeriodTo() { return periodTo; }
        public void setPeriodTo(String v) { this.periodTo = v; }
        @XmlElement public String getGrossAmount() { return grossAmount; }
        public void setGrossAmount(String v) { this.grossAmount = v; }
        @XmlElement public String getCommissionAmount() { return commissionAmount; }
        public void setCommissionAmount(String v) { this.commissionAmount = v; }
        @XmlElement public String getVatWithholding() { return vatWithholding; }
        public void setVatWithholding(String v) { this.vatWithholding = v; }
        @XmlElement public String getNetPayout() { return netPayout; }
        public void setNetPayout(String v) { this.netPayout = v; }
        @XmlElement public String getPayoutTid() { return payoutTid; }
        public void setPayoutTid(String v) { this.payoutTid = v; }
        @XmlElement(name = "line")
        public List<InvoiceLine> getLines() { return lines; }
        public void setLines(List<InvoiceLine> v) { this.lines = v; }
    }

    @XmlAccessorType(XmlAccessType.NONE)
    public static class InvoiceLine {
        public String orderId;
        public String lineGross;
        public String lineCommission;
        @XmlElement public String getOrderId() { return orderId; }
        public void setOrderId(String v) { this.orderId = v; }
        @XmlElement public String getLineGross() { return lineGross; }
        public void setLineGross(String v) { this.lineGross = v; }
        @XmlElement public String getLineCommission() { return lineCommission; }
        public void setLineCommission(String v) { this.lineCommission = v; }
    }
}
