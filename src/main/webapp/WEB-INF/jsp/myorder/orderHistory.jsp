<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
         import="java.util.*, com.shopmall.common.util.JspViewUtil" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html><head><title>ShopMall - My Orders</title><meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<%@ include file="/WEB-INF/jsp/inc/head.jsp" %>
<%@ include file="/WEB-INF/jsp/inc/order-styles.jsp" %></head><body>
<div id="wrap">
  <%@ include file="/WEB-INF/jsp/inc/top.jsp" %>
  <div id="main">
    <%@ include file="/WEB-INF/jsp/inc/myaccount.jsp" %>
    <div id="content">
      <div class="secttl">My Orders</div>
      <%
         List orders = (List) request.getAttribute("orders");
         Integer orderCount = (Integer) request.getAttribute("orderCount");
         Integer lifetimeSpend = (Integer) request.getAttribute("lifetimeSpend");
         int viewSum = 0;   // the VIEW re-sums the shown rows, independent of the controller's number
      %>
      <p>Total <b><%= orderCount == null ? 0 : orderCount.intValue() %></b> orders &middot;
         Lifetime spend <b><%= JspViewUtil.formatKrw(lifetimeSpend) %></b> won</p>

      <% if (orders == null || orders.isEmpty()) { %>
        <div class="empty">No orders yet. <a href="/">Start shopping</a></div>
      <% } else { %>
        <table class="list order-list">
          <tr><th>Order #</th><th>Date</th><th>Status</th><th>Total</th><th></th></tr>
          <%
             for (Object o : orders) {
                 Map row = (Map) o;
                 long oid = ((Number) row.get("ORDER_ID")).longValue();
                 String odate = String.valueOf(row.get("ORDER_DATE"));
                 int status = row.get("STATUS") == null ? 0 : ((Number) row.get("STATUS")).intValue();
                 int total = row.get("TOTAL_PRICE") == null ? 0 : ((Number) row.get("TOTAL_PRICE")).intValue();
                 viewSum += total;
                 // inline status decode — FOURTH duplicate of the label (after SQL CASE, service, JspViewUtil)
                 String label;
                 switch (status) {
                     case 1:  label = "PLACED"; break;
                     case 2:  label = "PAID"; break;
                     case 3:  label = "SHIPPED"; break;
                     case 4:  label = "CANCELLED"; break;
                     default: label = "UNKNOWN";
                 }
          %>
            <tr>
              <td><a href="/mypage/order?orderId=<%= oid %>">#<%= oid %></a></td>
              <td><%= odate %></td>
              <td><%= label %></td>
              <td><%= JspViewUtil.formatKrw(Integer.valueOf(total)) %> won</td>
              <td><a href="/mypage/order/receipt?orderId=<%= oid %>" class="btn-cart" style="text-decoration:none;">Receipt</a></td>
            </tr>
          <% } %>
          <tr><td colspan="3" style="text-align:right;"><b>Sum of shown:</b></td>
              <td colspan="2"><b><%= JspViewUtil.formatKrw(Integer.valueOf(viewSum)) %> won</b></td></tr>
        </table>
      <% } %>
    </div>
    <div class="clear"></div>
  </div>
  <%@ include file="/WEB-INF/jsp/inc/footer.jsp" %>
</div></body></html>
