package com.shopmall.web;

import com.shopmall.service.ProductService;
import com.shopmall.vo.ProductVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@ControllerAdvice
public class GlobalModelAdvice {

    @Autowired
    private ProductService productService;

    // exposes the category list to every JSP for the nav bar / sidebar
    @ModelAttribute("categories")
    public List<String> categories() {
        Set<String> cats = new LinkedHashSet<String>();
        for (ProductVO p : productService.getOnSaleProducts()) {
            cats.add(p.getCategory());
        }
        return new ArrayList<String>(cats);
    }
}
