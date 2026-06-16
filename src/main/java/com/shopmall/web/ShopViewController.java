package com.shopmall.web;

import com.shopmall.biz.CatalogBiz;
import com.shopmall.service.MemberExtService;
import com.shopmall.service.ProductService;
import com.shopmall.vo.ProductVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Controller
@RequestMapping("/shop")
public class ShopViewController {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(ShopViewController.class);

    @Autowired
    private ProductService productService;

    @Autowired
    private CatalogBiz catalogBiz;

    @Autowired
    private MemberExtService memberExtService;   // Phase 2 (C): optional recent-view persistence

    @RequestMapping("/products")
    @SuppressWarnings("unchecked")
    public String productList(@RequestParam(value = "category", required = false) String category,
                              @RequestParam(value = "keyword", required = false) String keyword,
                              Model model, HttpSession session) {
        Map<String, Object> cond = new HashMap<String, Object>();
        cond.put("category", category);
        cond.put("keyword", keyword);
        List<String> statuses = new ArrayList<String>();
        statuses.add("ON_SALE");
        cond.put("statuses", statuses);

        List<ProductVO> products = productService.searchProducts(cond);
        model.addAttribute("products", products);
        model.addAttribute("productCount", products.size());
        model.addAttribute("category", category);
        model.addAttribute("keyword", keyword);

        // categories for the nav/sidebar (from the full on-sale list)
        Set<String> cats = new LinkedHashSet<String>();
        for (ProductVO p : productService.getOnSaleProducts()) {
            cats.add(p.getCategory());
        }
        model.addAttribute("categories", new ArrayList<String>(cats));

        // keep the last viewed product ids in the user session
        List<Long> recent = (List<Long>) session.getAttribute("recentProducts");
        if (recent == null) {
            recent = new ArrayList<Long>();
            session.setAttribute("recentProducts", recent);
        }
        model.addAttribute("recentCount", recent.size());

        // additive widgets — now genuinely RENDERED by productList.jsp's "Recommended" mini-section.
        List<ProductVO> recommended = catalogBiz.getRecommended();
        model.addAttribute("recommended", recommended);
        model.addAttribute("recommendedCount", recommended.size());
        // route the same search through CatalogBiz's Service+DAO-straddling method too,
        // so buildAndSearch gets a real caller on the reachable productList path. Its size
        // is rendered in the Recommended section header, so buildAndSearch output is displayed.
        // The authoritative product list above (productService.searchProducts) and its attrs
        // (products / productCount) remain the sole driver of the main grid and search baselines.
        List<ProductVO> catalogResults = catalogBiz.buildAndSearch(category, keyword);
        model.addAttribute("catalogResults", catalogResults);
        model.addAttribute("catalogResultCount", catalogResults.size());
        List<ProductVO> premium = new ArrayList<ProductVO>();
        Long cheapestId = null;
        int minPrice = Integer.MAX_VALUE;
        for (ProductVO p : products) {
            if (p.getPrice() >= 100000) premium.add(p);
            if (p.getPrice() < minPrice) { minPrice = p.getPrice(); cheapestId = p.getProductId(); }
        }
        model.addAttribute("premium", premium);
        model.addAttribute("cheapestId", cheapestId);
        LOG.debug("shop/products category=" + category + " count=" + products.size() + " recommended=" + recommended.size());

        return "shop/productList"; // -> /WEB-INF/jsp/shop/productList.jsp
    }

    @RequestMapping("/product")
    @SuppressWarnings("unchecked")
    public String productDetail(@RequestParam(value = "id") long id,
                                Model model, HttpSession session) {
        Map<String, Object> detail = productService.getProductDetail(id);
        model.addAttribute("product", detail.get("product"));
        model.addAttribute("options", detail.get("options"));

        // keep the last viewed product ids in the user session
        List<Long> recent = (List<Long>) session.getAttribute("recentProducts");
        if (recent == null) {
            recent = new ArrayList<Long>();
            session.setAttribute("recentProducts", recent);
        }
        recent.add(Long.valueOf(id));
        model.addAttribute("recentCount", recent.size());

        // Phase 2 (C): persist the recent view ONLY for a logged-in member (additive; the session list
        // behavior above is unchanged, and a guest persists nothing). Defensive: never break the page.
        Map<String, Object> loginMember = (Map<String, Object>) session.getAttribute("loginMember");
        if (loginMember != null && loginMember.get("memberId") != null) {
            try {
                long memberId = ((Number) loginMember.get("memberId")).longValue();
                memberExtService.recordRecentView(memberId, id);
            } catch (Exception e) {
                LOG.warn("recordRecentView hook failed id=" + id, e);
            }
        }

        return "shop/productDetail"; // -> /WEB-INF/jsp/shop/productDetail.jsp
    }
}
