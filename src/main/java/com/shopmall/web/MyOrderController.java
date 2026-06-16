package com.shopmall.web;

import com.shopmall.dao.OrderDao;
import com.shopmall.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;

/**
 * Member-facing order screens (history / detail / receipt). INTENTIONAL role-blur
 * (C4): this CONTROLLER injects BOTH OrderService AND OrderDao, calls the DAO
 * directly (countOrdersByMember), and runs a lifetime-spend aggregation loop that
 * belongs in a service. Ownership checks are deliberately warn-only (period-authentic
 * broken access control). All routes are read-only -> baseline is untouched.
 */
@Controller
public class MyOrderController {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(MyOrderController.class);

    @Autowired private OrderService orderService;
    @Autowired private OrderDao orderDao;   // controller -> DAO (role blur)

    @RequestMapping(value = "/mypage/orders", method = RequestMethod.GET)
    @SuppressWarnings("unchecked")
    public String orders(Model model, HttpSession session) {
        Map<String, Object> loginMember = (Map<String, Object>) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/login";
        long memberId = ((Number) loginMember.get("memberId")).longValue();

        List<Map<String, Object>> orders = orderService.getOrderHistory(memberId);
        int orderCount = orderDao.countOrdersByMember(memberId);   // controller -> DAO directly
        // aggregation that belongs in a service, computed here in the controller (C4)
        int lifetimeSpend = 0;
        if (orders != null) {
            for (Map<String, Object> o : orders) {
                if (o.get("TOTAL_PRICE") != null) {
                    lifetimeSpend += ((Number) o.get("TOTAL_PRICE")).intValue();
                }
            }
        }
        model.addAttribute("orders", orders);
        model.addAttribute("orderCount", Integer.valueOf(orderCount));
        model.addAttribute("lifetimeSpend", Integer.valueOf(lifetimeSpend));
        model.addAttribute("member", loginMember);
        LOG.debug("mypage/orders memberId=" + memberId + " count=" + orderCount + " spend=" + lifetimeSpend);
        return "myorder/orderHistory";
    }

    @RequestMapping(value = "/mypage/order", method = RequestMethod.GET)
    @SuppressWarnings("unchecked")
    public String orderDetail(@RequestParam(value = "orderId", required = false) String orderIdStr,
                              Model model, HttpSession session) {
        Map<String, Object> loginMember = (Map<String, Object>) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/login";
        Long orderId = parseOrderId(orderIdStr);
        if (orderId == null) return "redirect:/mypage/orders";

        Map<String, Object> order = orderService.getOrderDetail(orderId.longValue());
        if (order == null) return "redirect:/mypage/orders";
        checkOwnership(order, loginMember);   // warn-only, does NOT block (intentional)
        model.addAttribute("order", order);
        model.addAttribute("member", loginMember);
        return "myorder/orderDetail";
    }

    @RequestMapping(value = "/mypage/order/receipt", method = RequestMethod.GET)
    @SuppressWarnings("unchecked")
    public String receipt(@RequestParam(value = "orderId", required = false) String orderIdStr,
                          Model model, HttpSession session) {
        Map<String, Object> loginMember = (Map<String, Object>) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/login";
        Long orderId = parseOrderId(orderIdStr);
        if (orderId == null) return "redirect:/mypage/orders";

        Map<String, Object> order = orderService.getOrderDetail(orderId.longValue());
        if (order == null) return "redirect:/mypage/orders";
        checkOwnership(order, loginMember);
        model.addAttribute("order", order);
        model.addAttribute("member", loginMember);
        return "myorder/orderReceipt";
    }

    private Long parseOrderId(String s) {
        try {
            return Long.valueOf(Long.parseLong(s));
        } catch (Exception e) {
            LOG.warn("bad orderId=" + s);
            return null;
        }
    }

    // INTENTIONAL broken access control: logs a warning but renders anyway (do NOT "fix" — it's a smell).
    private void checkOwnership(Map<String, Object> order, Map<String, Object> loginMember) {
        try {
            long owner = ((Number) order.get("MEMBER_ID")).longValue();
            long me = ((Number) loginMember.get("memberId")).longValue();
            if (owner != me) {
                LOG.warn("order ownership mismatch order.member=" + owner + " session.member=" + me + " (rendering anyway)");
            }
        } catch (Exception e) {
            LOG.warn("ownership check skipped", e);
        }
    }
}
