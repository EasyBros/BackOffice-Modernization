<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
         import="java.util.*, com.shopmall.common.util.JspViewUtil" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html><head><title>ShopMall - Order Detail</title><meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<%@ include file="/WEB-INF/jsp/inc/head.jsp" %>
<%@ include file="/WEB-INF/jsp/inc/order-styles.jsp" %></head><body>
<div id="wrap">
  <%@ include file="/WEB-INF/jsp/inc/top.jsp" %>
  <div id="main">
    <%@ include file="/WEB-INF/jsp/inc/myaccount.jsp" %>
    <div id="content">
      <%
         Map order = (Map) request.getAttribute("order");
         long oid = ((Number) order.get("ORDER_ID")).longValue();
         String odate = String.valueOf(order.get("ORDER_DATE"));
         int status = order.get("STATUS") == null ? 0 : ((Number) order.get("STATUS")).intValue();
         int persistedTotal = order.get("TOTAL_PRICE") == null ? 0 : ((Number) order.get("TOTAL_PRICE")).intValue();
         int persistedShip = order.get("SHIPPING_FEE") == null ? 0 : ((Number) order.get("SHIPPING_FEE")).intValue();
         int persistedVat = order.get("VAT") == null ? 0 : ((Number) order.get("VAT")).intValue();
         List items = (List) order.get("items");
         // status decode inline — FOURTH duplicate (detail copy)
         String label;
         switch (status) {
             case 1:  label = "PLACED"; break;
             case 2:  label = "PAID"; break;
             case 3:  label = "SHIPPED"; break;
             case 4:  label = "CANCELLED"; break;
             default: label = "UNKNOWN";
         }
         // the VIEW RE-COMPUTES subtotal/VAT/shipping, independent of the persisted values (C3 scattered logic).
         int viewSubtotal = JspViewUtil.subtotalOf(items);
         int viewVat = viewSubtotal * 10 / 110;            // 10 hardcoded literal (C6), NOT Constants.VAT_RATE
         int viewShip = viewSubtotal >= 50000 ? 0 : 2500;  // 50000 / 2500 hardcoded again (C6)
      %>
      <div class="secttl">Order #<%= oid %></div>
      <div class="panel">
        <table class="form">
          <tr><td class="lbl">Order Date</td><td><%= odate %></td></tr>
          <tr><td class="lbl">Status</td><td><b><%= label %></b></td></tr>
          <tr><td class="lbl">Customer</td><td><%= order.get("MEMBER_NAME") %> (<%= order.get("MEMBER_GRADE") %>)</td></tr>
          <tr><td class="lbl">Pay Method</td><td><%= order.get("PAY_METHOD") %></td></tr>
        </table>
      </div>

      <table class="list order-list">
        <tr><th>Product</th><th>Option</th><th>Qty</th><th>Unit</th><th>Line</th></tr>
        <%
           if (items != null) {
             for (Object it : items) {
               Map line = (Map) it;
               int qty = line.get("QTY") == null ? 0 : ((Number) line.get("QTY")).intValue();
               int up = line.get("UNIT_PRICE") == null ? 0 : ((Number) line.get("UNIT_PRICE")).intValue();
               int lineAmt = qty * up;   // recomputed in the view rather than trusting LINE_AMOUNT
        %>
          <tr>
            <td><%= line.get("PRODUCT_NAME") %></td>
            <td><%= line.get("OPTION_NAME") %></td>
            <td><%= qty %></td>
            <td><%= JspViewUtil.formatKrw(Integer.valueOf(up)) %></td>
            <td><%= JspViewUtil.formatKrw(Integer.valueOf(lineAmt)) %></td>
          </tr>
        <%   }
           } %>
      </table>

      <div class="panel" style="margin-top:12px;">
        <table class="form">
          <tr><td class="lbl">Subtotal (view-calc)</td><td><%= JspViewUtil.formatKrw(Integer.valueOf(viewSubtotal)) %> won</td></tr>
          <tr><td class="lbl">VAT (view-calc)</td><td><%= JspViewUtil.formatKrw(Integer.valueOf(viewVat)) %> won</td></tr>
          <tr><td class="lbl">Shipping (view-calc)</td><td><%= JspViewUtil.formatKrw(Integer.valueOf(viewShip)) %> won</td></tr>
          <tr><td class="lbl">Persisted VAT</td><td><%= JspViewUtil.formatKrw(Integer.valueOf(persistedVat)) %> won</td></tr>
          <tr><td class="lbl">Persisted Shipping</td><td><%= JspViewUtil.formatKrw(Integer.valueOf(persistedShip)) %> won</td></tr>
          <tr><td class="lbl"><b>Charged Total</b></td><td><b><%= JspViewUtil.formatKrw(Integer.valueOf(persistedTotal)) %> won</b></td></tr>
        </table>
      </div>

      <div style="margin-top:12px;">
        <a href="/mypage/order/receipt?orderId=<%= oid %>" class="btn-cart" style="text-decoration:none;">Print Receipt</a>
        &nbsp;<a href="/mypage/return?orderId=<%= oid %>" class="btn-cart" style="text-decoration:none;">Request Return</a>
        &nbsp;<a href="/mypage/orders" class="btn-cart" style="text-decoration:none;">Back to list</a>
      </div>
    </div>
    <div class="clear"></div>
  </div>
  <%@ include file="/WEB-INF/jsp/inc/footer.jsp" %>
</div></body></html>
