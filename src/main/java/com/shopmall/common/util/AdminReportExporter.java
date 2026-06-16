package com.shopmall.common.util;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.Marshaller;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Phase 3 sales-report XML exporter. This is the SECOND (and intentionally LAST in budget) javax.xml.bind
 * JAXB site in the program (OrderXmlExporter is the first). Unlike OrderXmlExporter's convenience
 * JAXB.marshal facade, this uses an explicit @XmlRootElement DTO + JAXBContext + Marshaller (same JDK11 trap
 * family, different variant): javax.xml.bind ships inside JDK8 (build PASSES) but was removed in JDK11/17
 * (build would FAIL to compile this class) -- the intentional version trap (C7). Marshals to an in-memory
 * String only; NO file writes. Maps the UPPERCASE HashMap keys of SalesReportService.getSalesByCategory
 * (CATEGORY/UNITS/REVENUE) onto the DTO.
 */
public final class AdminReportExporter {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(AdminReportExporter.class);

    private AdminReportExporter() {}

    public static String toXml(List<Map<String, Object>> categoryRows) {
        SalesReport report = new SalesReport();
        report.rows = new ArrayList<CategoryRow>();
        if (categoryRows != null) {
            for (Map<String, Object> r : categoryRows) {
                CategoryRow row = new CategoryRow();
                row.category = r.get("CATEGORY") == null ? "" : String.valueOf(r.get("CATEGORY"));
                row.units = r.get("UNITS") == null ? "0" : String.valueOf(r.get("UNITS"));
                row.revenue = r.get("REVENUE") == null ? "0" : String.valueOf(r.get("REVENUE"));
                report.rows.add(row);
            }
        }
        try {
            JAXBContext ctx = JAXBContext.newInstance(SalesReport.class);
            Marshaller m = ctx.createMarshaller();
            m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
            StringWriter sw = new StringWriter();
            m.marshal(report, sw);
            return sw.toString();
        } catch (Exception e) {
            LOG.error("AdminReportExporter.toXml failed", e);
            return "<salesReport/>";
        }
    }

    @XmlRootElement(name = "salesReport")
    public static class SalesReport {
        public List<CategoryRow> rows;
        @XmlElement(name = "row")
        public List<CategoryRow> getRows() { return rows; }
        public void setRows(List<CategoryRow> rows) { this.rows = rows; }
    }

    public static class CategoryRow {
        public String category;
        public String units;
        public String revenue;
        @XmlElement public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        @XmlElement public String getUnits() { return units; }
        public void setUnits(String units) { this.units = units; }
        @XmlElement public String getRevenue() { return revenue; }
        public void setRevenue(String revenue) { this.revenue = revenue; }
    }
}
