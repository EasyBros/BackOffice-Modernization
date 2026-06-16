package com.shopmall.web;

import com.shopmall.service.SalesReportService;
import com.shopmall.common.util.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/api/reports/sales")
public class ReportController {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(ReportController.class);
    @Autowired private SalesReportService salesReportService;

    @RequestMapping(value="/daily", method=RequestMethod.GET)
    @ResponseBody public List<Map<String,Object>> daily(@RequestParam(value="from",required=false) String from,
                                                        @RequestParam(value="to",required=false) String to) {
        String f = from == null ? "20000101" : from;
        String t = to == null ? DateUtil.today() : to;
        return salesReportService.getSalesDaily(f, t);
    }
    @RequestMapping(value="/by-category", method=RequestMethod.GET)
    @ResponseBody public List<Map<String,Object>> byCategory(@RequestParam(value="minRevenue",required=false,defaultValue="0") int m) { return salesReportService.getSalesByCategory(m); }
    @RequestMapping(value="/by-grade", method=RequestMethod.GET)
    @ResponseBody public List<Map<String,Object>> byGrade() { return salesReportService.getSalesByGrade(); }
    @RequestMapping(value="/by-paymethod", method=RequestMethod.GET)
    @ResponseBody public List<Map<String,Object>> byPayMethod() { return salesReportService.getSalesByPayMethod(); }
    @RequestMapping(value="/top-spenders", method=RequestMethod.GET)
    @ResponseBody public List<Map<String,Object>> topSpenders(@RequestParam(value="limit",required=false,defaultValue="10") int l) { return salesReportService.getTopSpenders(l); }
    @RequestMapping(value="/monthly", method=RequestMethod.GET)
    @ResponseBody public List<Map<String,Object>> monthly() { return salesReportService.getMonthlyRevenue(); }
}
