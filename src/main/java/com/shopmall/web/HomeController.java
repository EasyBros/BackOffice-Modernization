package com.shopmall.web;

import com.shopmall.common.Constants;
import com.shopmall.service.ProductService;
import com.shopmall.vo.ProductVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Controller
public class HomeController {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(HomeController.class);

    @Autowired
    private ProductService productService;

    @RequestMapping("/")
    public String home(Model model) {
        List<ProductVO> products = productService.getOnSaleProducts();
        model.addAttribute("products", products);
        model.addAttribute("productCount", products.size());

        // distinct categories for the nav bar
        Set<String> cats = new LinkedHashSet<String>();
        for (ProductVO p : products) {
            cats.add(p.getCategory());
        }
        model.addAttribute("categories", new ArrayList<String>(cats));

        // derived attributes for the landing page widgets (currently ignored by home.jsp)
        long sum = 0;
        int featuredCount = 0;
        Map<String, Integer> categoryCounts = new LinkedHashMap<String, Integer>();
        for (ProductVO p : products) {
            sum += p.getPrice();
            if (p.getPrice() >= 30000) featuredCount++;
            Integer c = categoryCounts.get(p.getCategory());
            categoryCounts.put(p.getCategory(), Integer.valueOf(c == null ? 1 : c.intValue() + 1));
        }
        int avgPrice = products.isEmpty() ? 0 : (int) (sum / products.size());
        model.addAttribute("featuredCount", Integer.valueOf(featuredCount));
        model.addAttribute("avgPrice", Integer.valueOf(avgPrice));
        model.addAttribute("categoryCounts", categoryCounts);
        model.addAttribute("featuredLimit", Integer.valueOf(8));
        int hr = new GregorianCalendar().get(Calendar.HOUR_OF_DAY);
        boolean businessHours = hr >= Constants.BUSINESS_OPEN_HOUR && hr < Constants.BUSINESS_CLOSE_HOUR;
        model.addAttribute("businessHours", Boolean.valueOf(businessHours));
        LOG.debug("home productCount=" + products.size() + " featuredCount=" + featuredCount + " avgPrice=" + avgPrice);

        return "home"; // -> /WEB-INF/jsp/home.jsp
    }
}
