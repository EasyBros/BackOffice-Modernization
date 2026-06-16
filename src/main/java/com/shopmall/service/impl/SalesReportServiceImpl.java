package com.shopmall.service.impl;
import com.shopmall.dao.OrderDao;
import com.shopmall.service.SalesReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
@Service
public class SalesReportServiceImpl implements SalesReportService {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(SalesReportServiceImpl.class);
    @Autowired private OrderDao orderDao;
    public List<Map<String,Object>> getSalesDaily(String fromYmd, String toYmd) {
        Map<String,Object> p = new HashMap<String,Object>(); p.put("fromYmd", fromYmd); p.put("toYmd", toYmd);
        return orderDao.salesDaily(p);
    }
    public List<Map<String,Object>> getSalesByCategory(int minRevenue) {
        Map<String,Object> p = new HashMap<String,Object>(); p.put("minRevenue", Integer.valueOf(minRevenue));
        return orderDao.salesByCategory(p);
    }
    public List<Map<String,Object>> getSalesByGrade() { return orderDao.salesByGrade(); }
    public List<Map<String,Object>> getSalesByPayMethod() { return orderDao.salesByPayMethod(); }
    public List<Map<String,Object>> getTopSpenders(int limit) {
        Map<String,Object> p = new HashMap<String,Object>(); p.put("limit", Integer.valueOf(limit));
        return orderDao.topSpenders(p);
    }
    public List<Map<String,Object>> getMonthlyRevenue() { return orderDao.monthlyRevenue(); }
}
