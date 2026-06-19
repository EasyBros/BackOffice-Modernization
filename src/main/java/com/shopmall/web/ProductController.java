package com.shopmall.web;

import com.shopmall.common.Constants;
import com.shopmall.dao.MemberDao;
import com.shopmall.service.ProductService;
import com.shopmall.vo.ProductVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/api/products")
public class ProductController {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(ProductController.class);

    @Autowired
    private ProductService productService;

    @Autowired
    private MemberDao memberDao;

    @RequestMapping(method = RequestMethod.GET)
    @ResponseBody
    public List<ProductVO> list() {
        return productService.getOnSaleProducts();
    }

    @RequestMapping(value = "/search", method = RequestMethod.GET)
    @ResponseBody
    public List<ProductVO> search(@RequestParam Map<String, Object> params) {
        Map<String, Object> cond = new HashMap<String, Object>();
        cond.put("keyword", params.get("keyword"));
        cond.put("category", params.get("category"));
        if (params.get("minPrice") != null) cond.put("minPrice", Integer.valueOf(String.valueOf(params.get("minPrice"))));
        if (params.get("maxPrice") != null) cond.put("maxPrice", Integer.valueOf(String.valueOf(params.get("maxPrice"))));
        // TODO: status filter from request params (hardcoded to ON_SALE for now)
        List<String> statuses = new ArrayList<String>();
        statuses.add("ON_SALE");
        cond.put("statuses", statuses);
        return productService.searchProducts(cond);
    }

    @RequestMapping(value = "/{id}", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> detail(@PathVariable("id") long id) {
        return productService.getProductDetail(id);
    }

    @RequestMapping(value = "/{id}/quote", method = RequestMethod.GET)
    @ResponseBody
    public java.util.Map<String, Object> quote(@PathVariable("id") long id, @RequestParam java.util.Map<String, Object> params) {
        java.util.Map<String, Object> r = new java.util.HashMap<String, Object>();
        com.shopmall.vo.ProductVO p = productService.getProduct(id);
        java.util.Map<String, Object> detail = productService.getProductDetail(id);
        @SuppressWarnings("unchecked")
        java.util.List<com.shopmall.vo.ProductOptionVO> opts = (java.util.List<com.shopmall.vo.ProductOptionVO>) detail.get("options");
        int unit = p == null ? 0 : p.getPrice();
        if (params.get("memberId") != null) {                            // controller doing biz pricing
            long mid = Long.parseLong(String.valueOf(params.get("memberId")));
            java.util.Map<String, Object> m = memberDao.findById(mid);
            if (m != null && "A".equals(m.get("GRADE"))) unit = unit * 95 / 100;
        }
        r.put("product", p); r.put("options", opts); r.put("quotedPrice", Integer.valueOf(unit));
        return r;
    }

    @RequestMapping(value = "/summary", method = RequestMethod.GET)
    @ResponseBody
    public java.util.List<java.util.Map<String, Object>> summary() { return productService.getCategorySummary(); }

    @RequestMapping(value = "/top", method = RequestMethod.GET)
    @ResponseBody
    public java.util.List<java.util.Map<String, Object>> top(@RequestParam(value = "n", required = false, defaultValue = "5") int n) { return productService.getTopSellers(n); }

    @RequestMapping(value = "/lowstock", method = RequestMethod.GET)
    @ResponseBody
    public java.util.List<java.util.Map<String, Object>> lowstock(@RequestParam(value = "threshold", required = false, defaultValue = "30") int t) { return productService.getLowStock(t); }

    @RequestMapping(value = "/paged", method = RequestMethod.GET)
    @ResponseBody
    public java.util.List<com.shopmall.vo.ProductVO> paged(@RequestParam(value = "page", required = false, defaultValue = "0") int page) { return productService.getProductsPaged(page, Constants.PAGE_SIZE); }
}
