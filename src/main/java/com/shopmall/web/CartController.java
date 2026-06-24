package com.shopmall.web;

import com.shopmall.common.util.ValidationUtil;
import com.shopmall.service.OrderService;
import com.shopmall.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class CartController {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(CartController.class);

    @Autowired
    private ProductService productService;

    @Autowired
    private OrderService orderService;

    @RequestMapping(value = "/cart", method = RequestMethod.GET)
    public String view() {
        // cart list is read straight from the session in the JSP
        return "cart";
    }

    @RequestMapping(value = "/cart/add", method = RequestMethod.POST)
    public String add(@RequestParam("optionId") long optionId,
                      @RequestParam(value = "qty", required = false, defaultValue = "1") int qty,
                      @RequestParam(value = "buyNow", required = false) String buyNow,
                      HttpSession session, RedirectAttributes ra) {

        Map<String, Object> opt = productService.findOptionById(optionId);
        if (opt == null) {
            return "redirect:/cart";
        }

        List<Map<String, Object>> cart = getCart(session);

        int basePrice = ValidationUtil.toInt(opt.get("BASE_PRICE"));
        int extraPrice = ValidationUtil.toInt(opt.get("EXTRA_PRICE"));

        Map<String, Object> item = new HashMap<String, Object>();
        item.put("optionId", Long.valueOf(ValidationUtil.toLong(opt.get("OPTION_ID"))));
        item.put("productId", Long.valueOf(ValidationUtil.toLong(opt.get("PRODUCT_ID"))));
        item.put("name", String.valueOf(opt.get("PRODUCT_NAME")));
        item.put("optionName", String.valueOf(opt.get("OPTION_NAME")));
        item.put("unitPrice", Integer.valueOf(basePrice + extraPrice));
        item.put("qty", Integer.valueOf(qty));
        cart.add(item);

        // buyNow currently behaves the same as a normal add (straight to cart)
        return "redirect:/cart";
    }

    @RequestMapping(value = "/cart/remove", method = RequestMethod.POST)
    public String remove(@RequestParam("idx") int idx, HttpSession session, RedirectAttributes ra) {
        List<Map<String, Object>> cart = getCart(session);
        if (idx >= 0 && idx < cart.size()) {
            cart.remove(idx);
        }
        return "redirect:/cart";
    }

    @RequestMapping(value = "/cart/order", method = RequestMethod.POST)
    public String order(HttpSession session, RedirectAttributes ra) {
        LOG.info("POST /cart/order");
        Map<String, Object> loginMember = (Map<String, Object>) session.getAttribute("loginMember");
        if (loginMember == null) {
            return "redirect:/login";
        }

        List<Map<String, Object>> cart = getCart(session);
        if (cart.isEmpty()) {
            return "redirect:/cart";
        }

        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        for (int i = 0; i < cart.size(); i++) {
            Map<String, Object> ci = cart.get(i);
            Map<String, Object> line = new HashMap<String, Object>();
            line.put("optionId", ci.get("optionId"));
            line.put("qty", ci.get("qty"));
            items.add(line);
        }

        Map<String, Object> param = new HashMap<String, Object>();
        param.put("memberId", Long.valueOf(ValidationUtil.toLong(loginMember.get("memberId"))));
        param.put("items", items);

        Object result = orderService.placeOrder(param);
        if (result instanceof Long && ((Long) result).longValue() == -1L) {
            return "redirect:/cart?soldout=1";
        }

        // success -- empty the cart
        session.setAttribute("cart", new ArrayList<Map<String, Object>>());
        return "redirect:/cart?ordered=1";
    }

    private List<Map<String, Object>> getCart(HttpSession session) {
        List<Map<String, Object>> cart = (List<Map<String, Object>>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<Map<String, Object>>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }
}
