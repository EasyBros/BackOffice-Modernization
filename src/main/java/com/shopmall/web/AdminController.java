package com.shopmall.web;

import com.shopmall.common.util.AdminReportExporter;
import com.shopmall.common.util.ValidationUtil;
import com.shopmall.dao.AdminDao;
import com.shopmall.dao.OrderDao;
import com.shopmall.dao.ProductDao;
import com.shopmall.service.AdminProductService;
import com.shopmall.service.OrderService;
import com.shopmall.service.SalesReportService;
import com.shopmall.vo.ProductOptionVO;
import com.shopmall.vo.ProductVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * God admin controller (C4 role-blur, systematized). It @Autowires DAOs DIRECTLY (ProductDao/OrderDao/
 * AdminDao) alongside services, inlines policy + KPI math, and guards /admin/** with an in-handler
 * HttpSession check (NO Spring Security, NO HandlerInterceptor -- period-authentic insecure-by-design,
 * mirror of AuthController which also ignores the password). Because this controller lives in
 * com.shopmall.web it is OUTSIDE the service.impl tx pointcut, so the direct-DAO writes here are
 * non-atomic auto-commit (the intentional consistency smell). View names resolve to /WEB-INF/jsp/admin/*.jsp.
 */
@Controller
public class AdminController {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(AdminController.class);

    @Autowired private AdminDao adminDao;
    @Autowired private ProductDao productDao;            // C4: DAO injected directly into the controller
    @Autowired private OrderDao orderDao;                // C4
    @Autowired private SalesReportService salesReportService;
    @Autowired private AdminProductService adminProductService;
    @Autowired private OrderService orderService;        // reuse updateOrderStatus (no new math)

    // ---- guard helper (in-handler session check; insecure-by-design) ----
    private boolean authed(HttpSession session) {
        return session.getAttribute("adminUser") != null;
    }

    // ===== (1) shell + mock auth =====
    @RequestMapping(value = "/admin/login", method = RequestMethod.GET)
    public String loginForm() {
        return "admin/login";
    }

    @RequestMapping(value = "/admin/login", method = RequestMethod.POST)
    public String login(@RequestParam("loginId") String loginId,
                        @RequestParam(value = "password", required = false) String password,
                        HttpSession session) {
        // password is intentionally ignored -- no real auth (mirror of AuthController)
        if (ValidationUtil.isBlank(loginId)) {
            return "redirect:/admin/login?error=1";
        }
        Map<String, Object> row = adminDao.findByLoginId(loginId);
        if (row == null) {
            return "redirect:/admin/login?error=1";
        }
        Map<String, Object> adminUser = new HashMap<String, Object>();
        adminUser.put("adminId", row.get("ADMIN_ID"));
        adminUser.put("loginId", row.get("LOGIN_ID"));
        adminUser.put("name", row.get("NAME"));
        adminUser.put("role", row.get("ROLE"));
        session.setAttribute("adminUser", adminUser);
        LOG.info("admin login loginId=" + loginId + " role=" + row.get("ROLE"));
        return "redirect:/admin/dashboard";
    }

    @RequestMapping(value = "/admin/logout", method = RequestMethod.GET)
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login";
    }

    // ===== (3) statistics dashboard (first UI render of the orphaned report SQL) =====
    @RequestMapping(value = "/admin/dashboard", method = RequestMethod.GET)
    public String dashboard(@RequestParam(value = "from", required = false) String from,
                            @RequestParam(value = "to", required = false) String to,
                            Model model, HttpSession session) {
        if (!authed(session)) return "redirect:/admin/login";

        String f = ValidationUtil.isBlank(from) ? "20000101" : from;
        String t = ValidationUtil.isBlank(to) ? com.shopmall.common.util.DateUtil.today() : to;

        List<Map<String, Object>> salesDaily = salesReportService.getSalesDaily(f, t);
        List<Map<String, Object>> byCategory = salesReportService.getSalesByCategory(0);
        List<Map<String, Object>> byGrade = salesReportService.getSalesByGrade();
        List<Map<String, Object>> byPayMethod = salesReportService.getSalesByPayMethod();
        List<Map<String, Object>> topSpenders = salesReportService.getTopSpenders(10);
        List<Map<String, Object>> monthly = salesReportService.getMonthlyRevenue();

        // C4: KPI totals computed INLINE in the controller (role-blur). Reads UPPERCASE HashMap keys.
        long totalRevenue = 0L;
        long totalOrders = 0L;
        for (Map<String, Object> r : salesDaily) {
            totalRevenue += r.get("REVENUE") == null ? 0L : ((Number) r.get("REVENUE")).longValue();
            totalOrders += r.get("ORDER_CNT") == null ? 0L : ((Number) r.get("ORDER_CNT")).longValue();
        }
        long avgTicket = totalOrders == 0 ? 0L : (totalRevenue / totalOrders);

        model.addAttribute("salesDaily", salesDaily);
        model.addAttribute("byCategory", byCategory);
        model.addAttribute("byGrade", byGrade);
        model.addAttribute("byPayMethod", byPayMethod);
        model.addAttribute("topSpenders", topSpenders);
        model.addAttribute("monthly", monthly);
        model.addAttribute("kpiTotalRevenue", Long.valueOf(totalRevenue));
        model.addAttribute("kpiTotalOrders", Long.valueOf(totalOrders));
        model.addAttribute("kpiAvgTicket", Long.valueOf(avgTicket));
        model.addAttribute("navTab", "dashboard");
        return "admin/dashboard";
    }

    // JAXB export (the single new JAXB site). produces application/xml so the raw String is well-formed XML.
    @RequestMapping(value = "/admin/reports/export.xml", method = RequestMethod.GET, produces = "application/xml;charset=UTF-8")
    @ResponseBody
    public String exportXml(HttpSession session) {
        if (!authed(session)) return "<error>unauthorized</error>";
        List<Map<String, Object>> rows = salesReportService.getSalesByCategory(0);
        return AdminReportExporter.toXml(rows);   // load-bearing: response really goes through the JAXB site
    }

    // ===== (2) product CRUD + option/stock god-service =====
    @RequestMapping(value = "/admin/products", method = RequestMethod.GET)
    public String productList(Model model, HttpSession session) {
        if (!authed(session)) return "redirect:/admin/login";
        Map<String, Object> p = new HashMap<String, Object>();
        p.put("limit", Integer.valueOf(100));
        p.put("offset", Integer.valueOf(0));
        // READ only (seed untouched). findProductsPaged returns ON_SALE; SOLD_OUT created at runtime show via edit.
        model.addAttribute("products", productDao.findProductsPaged(p));
        model.addAttribute("onSaleCount", Integer.valueOf(productDao.countOnSale()));
        model.addAttribute("navTab", "products");
        return "admin/productList";
    }

    @RequestMapping(value = "/admin/products/new", method = RequestMethod.GET)
    public String productNewForm(Model model, HttpSession session) {
        if (!authed(session)) return "redirect:/admin/login";
        model.addAttribute("navTab", "products");
        return "admin/productForm";
    }

    @RequestMapping(value = "/admin/products/{id}/edit", method = RequestMethod.GET)
    public String productEditForm(@PathVariable("id") long id, Model model, HttpSession session) {
        if (!authed(session)) return "redirect:/admin/login";
        ProductVO product = productDao.findById(id);
        List<ProductOptionVO> options = productDao.findOptionsByProductId(id);
        model.addAttribute("product", product);
        model.addAttribute("options", options);
        model.addAttribute("navTab", "products");
        return "admin/productForm";
    }

    // god saveProduct (create/update/sold-out + options). Direct service call; redirect back to list.
    @RequestMapping(value = "/admin/products/save", method = RequestMethod.POST)
    public String productSave(@RequestParam(value = "productId", required = false) String productId,
                              @RequestParam("name") String name,
                              @RequestParam(value = "category", required = false) String category,
                              @RequestParam(value = "price", required = false) String price,
                              @RequestParam(value = "sellerName", required = false) String sellerName,
                              @RequestParam(value = "mode", required = false) String mode,
                              @RequestParam(value = "optionId", required = false) String[] optionIds,
                              @RequestParam(value = "optionName", required = false) String[] optionNames,
                              @RequestParam(value = "extraPrice", required = false) String[] extraPrices,
                              @RequestParam(value = "stockQty", required = false) String[] stockQtys,
                              HttpSession session) {
        if (!authed(session)) return "redirect:/admin/login";
        Map<String, Object> form = new HashMap<String, Object>();
        form.put("productId", productId);
        form.put("name", name);
        form.put("category", category);
        form.put("price", price);
        form.put("sellerName", sellerName);
        form.put("mode", mode);
        // pack parallel option arrays into a List<Map> (C4: controller assembling the service payload)
        List<Map<String, Object>> options = new ArrayList<Map<String, Object>>();
        if (optionNames != null) {
            for (int i = 0; i < optionNames.length; i++) {
                Map<String, Object> o = new HashMap<String, Object>();
                o.put("optionId", optionIds != null && i < optionIds.length ? optionIds[i] : null);
                o.put("optionName", optionNames[i]);
                o.put("extraPrice", extraPrices != null && i < extraPrices.length ? extraPrices[i] : "0");
                o.put("stockQty", stockQtys != null && i < stockQtys.length ? stockQtys[i] : "0");
                options.add(o);
            }
        }
        form.put("options", options);
        Map<String, Object> result = adminProductService.saveProduct(form);
        LOG.info("productSave result=" + result);
        return "redirect:/admin/products";
    }

    @RequestMapping(value = "/admin/products/{id}/soldout", method = RequestMethod.POST)
    public String productSoldOut(@PathVariable("id") long id, HttpSession session) {
        if (!authed(session)) return "redirect:/admin/login";
        adminProductService.setProductStatus(id, "SOLD_OUT");   // flips shared product.status (C3)
        return "redirect:/admin/products";
    }

    @RequestMapping(value = "/admin/options/{optionId}/stock", method = RequestMethod.POST)
    public String optionStock(@PathVariable("optionId") long optionId,
                              @RequestParam("stockQty") String stockQty,
                              @RequestParam(value = "productId", required = false) String productId,
                              HttpSession session) {
        if (!authed(session)) return "redirect:/admin/login";
        adminProductService.setOptionStock(optionId, ValidationUtil.toInt(stockQty));   // SAME row as reserveStock (C3)
        return productId == null ? "redirect:/admin/products" : "redirect:/admin/products/" + productId + "/edit";
    }

    // ===== order queue (reuse existing updateOrderStatus -- NO new math; status 5 never passed) =====
    @RequestMapping(value = "/admin/orders", method = RequestMethod.GET)
    public String orderQueue(@RequestParam(value = "from", required = false) String from,
                             @RequestParam(value = "to", required = false) String to,
                             Model model, HttpSession session) {
        if (!authed(session)) return "redirect:/admin/login";
        Map<String, Object> p = new HashMap<String, Object>();
        p.put("fromYmd", ValidationUtil.isBlank(from) ? "20000101" : from);
        p.put("toYmd", ValidationUtil.isBlank(to) ? "99991231" : to);
        model.addAttribute("orders", orderDao.findOrdersByDateRange(p));
        model.addAttribute("navTab", "orders");
        return "admin/orderQueue";
    }

    @RequestMapping(value = "/admin/orders/{id}/ship", method = RequestMethod.POST)
    public String ship(@PathVariable("id") long id, HttpSession session) {
        if (!authed(session)) return "redirect:/admin/login";
        orderService.updateOrderStatus(id, com.shopmall.common.Constants.STATUS_SHIPPED);   // 3
        return "redirect:/admin/orders";
    }

    @RequestMapping(value = "/admin/orders/{id}/cancel", method = RequestMethod.POST)
    public String cancel(@PathVariable("id") long id, HttpSession session) {
        if (!authed(session)) return "redirect:/admin/login";
        orderService.updateOrderStatus(id, com.shopmall.common.Constants.STATUS_CANCELLED);  // 4
        return "redirect:/admin/orders";
    }
}
