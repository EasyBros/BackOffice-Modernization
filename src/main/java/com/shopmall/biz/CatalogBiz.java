package com.shopmall.biz;

import com.shopmall.dao.ProductDao;
import com.shopmall.service.ProductService;
import com.shopmall.vo.ProductVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class CatalogBiz {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(CatalogBiz.class);

    @Autowired private ProductService productService;  // Biz -> Service
    @Autowired private ProductDao productDao;           // Biz -> DAO (straddles both)

    public List<ProductVO> getRecommended() {
        List<ProductVO> all = productService.getOnSaleProducts();
        List<ProductVO> rec = new ArrayList<ProductVO>();
        for (ProductVO p : all) { if (p.getPrice() >= 30000) rec.add(p); }   // in-Biz business filter
        return rec;
    }

    public List<ProductVO> buildAndSearch(String category, String keyword) {
        Map<String,Object> cond = new HashMap<String,Object>();   // Service-level orchestration in Biz
        cond.put("keyword", keyword);
        cond.put("category", category);
        List<String> statuses = new ArrayList<String>();
        statuses.add("ON_SALE");
        cond.put("statuses", statuses);
        return productDao.search(cond);   // Biz -> DAO directly
    }
}
