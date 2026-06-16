package com.shopmall.service;
import java.util.List; import java.util.Map;
public interface SalesReportService {
    List<Map<String,Object>> getSalesDaily(String fromYmd, String toYmd);
    List<Map<String,Object>> getSalesByCategory(int minRevenue);
    List<Map<String,Object>> getSalesByGrade();
    List<Map<String,Object>> getSalesByPayMethod();
    List<Map<String,Object>> getTopSpenders(int limit);
    List<Map<String,Object>> getMonthlyRevenue();
}
