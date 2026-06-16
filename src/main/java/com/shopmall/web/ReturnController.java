package com.shopmall.web;

import com.shopmall.service.OrderService;
import com.shopmall.service.ReturnService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;

/**
 * RMA endpoints. Mirrors OrderController's shapes: {id} PathVariable POST (like /ship, /cancel),
 * memberId RequestParam GET (like /api/orders/history), and a session-scriptlet-JSP route (like
 * MyOrderController). INTENTIONAL C4 layer-blur consistent with the rest of the app: the JSON endpoints
 * use METHOD-LEVEL @ResponseBody (Spring 3.2 — no class-level @ResponseBody / @RestController).
 */
@Controller
public class ReturnController {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(ReturnController.class);

    @Autowired private ReturnService returnService;
    @Autowired private OrderService orderService;

    // request a full return for an order -> computes refund, restocks, cancels payment, persists.
    @RequestMapping(value = "/api/orders/{id}/return", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> requestReturn(@PathVariable("id") long id,
                                             @RequestBody(required = false) Map<String, Object> param) {
        LOG.info("POST /api/orders/" + id + "/return");
        if (param == null) param = new java.util.HashMap<String, Object>();
        param.put("orderId", Long.valueOf(id));   // PathVariable wins over any body orderId
        return returnService.requestReturn(param);
    }

    @RequestMapping(value = "/api/returns/history", method = RequestMethod.GET)
    @ResponseBody
    public List<Map<String, Object>> history(@RequestParam("memberId") long memberId) {
        return returnService.getReturnHistory(memberId);
    }

    // member-facing claim form (scriptlet JSP). Session-guarded like MyOrderController.
    @RequestMapping(value = "/mypage/return", method = RequestMethod.GET)
    @SuppressWarnings("unchecked")
    public String claimForm(@RequestParam(value = "orderId", required = false) String orderIdStr,
                            Model model, HttpSession session) {
        Map<String, Object> loginMember = (Map<String, Object>) session.getAttribute("loginMember");
        if (loginMember == null) return "redirect:/login";
        Long orderId = parseOrderId(orderIdStr);
        if (orderId == null) return "redirect:/mypage/orders";
        Map<String, Object> order = orderService.getOrderDetail(orderId.longValue());
        if (order == null) return "redirect:/mypage/orders";
        model.addAttribute("order", order);
        model.addAttribute("member", loginMember);
        return "mypage/returnForm";
    }

    private Long parseOrderId(String s) {
        try {
            return Long.valueOf(Long.parseLong(s));
        } catch (Exception e) {
            LOG.warn("bad orderId=" + s);
            return null;
        }
    }
}
