<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
         import="java.util.*, com.shopmall.common.util.JspViewUtil" %>
<html><head><title>Receipt - ShopMall</title><meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<style type="text/css">
  body { font-family:"Courier New",monospace; font-size:12px; color:#222; background:#fff; }
  #receipt { width:360px; margin:20px auto; border:1px dashed #999; padding:18px; }
  #receipt h2 { text-align:center; font-size:16px; margin:0 0 4px 0; }
  #receipt .sub { text-align:center; color:#777; font-size:11px; margin-bottom:12px; }
  #receipt table { width:100%; border-collapse:collapse; }
  #receipt td { padding:3px 0; }
  #receipt .rt { text-align:right; }
  #receipt hr { border:0; border-top:1px dashed #bbb; margin:8px 0; }
  #receipt .tot { font-weight:bold; font-size:13px; }
  .noprint { text-align:center; margin:14px 0; }
  @media print { .noprint { display:none; } }
</style></head><body>
<%
   Map order = (Map) request.getAttribute("order");
   long oid = ((Number) order.get("ORDER_ID")).longValue();
   String odate = String.valueOf(order.get("ORDER_DATE"));
   int status = order.get("STATUS") == null ? 0 : ((Number) order.get("STATUS")).intValue();
   int total = order.get("TOTAL_PRICE") == null ? 0 : ((Number) order.get("TOTAL_PRICE")).intValue();
   int ship = order.get("SHIPPING_FEE") == null ? 0 : ((Number) order.get("SHIPPING_FEE")).intValue();
   int vat = order.get("VAT") == null ? 0 : ((Number) order.get("VAT")).intValue();
   List items = (List) order.get("items");
   String label;   // status decode inline (receipt copy)
   switch (status) {
       case 1:  label = "PLACED"; break;
       case 2:  label = "PAID"; break;
       case 3:  label = "SHIPPED"; break;
       case 4:  label = "CANCELLED"; break;
       default: label = "UNKNOWN";
   }
   int goods = JspViewUtil.subtotalOf(items);
%>
<div id="receipt">
  <h2>ShopMall</h2>
  <div class="sub">Order Receipt &middot; since 2012</div>
  <table>
    <tr><td>Order #</td><td class="rt"><%= oid %></td></tr>
    <tr><td>Date</td><td class="rt"><%= odate %> (<%= JspViewUtil.daysAgo(odate) %>)</td></tr>
    <tr><td>Status</td><td class="rt"><%= label %></td></tr>
  </table>
  <hr>
  <table>
    <%
       if (items != null) {
         for (Object it : items) {
           Map line = (Map) it;
           int qty = line.get("QTY") == null ? 0 : ((Number) line.get("QTY")).intValue();
           int up = line.get("UNIT_PRICE") == null ? 0 : ((Number) line.get("UNIT_PRICE")).intValue();
    %>
      <tr><td><%= line.get("PRODUCT_NAME") %> x<%= qty %></td>
          <td class="rt"><%= JspViewUtil.formatKrw(Integer.valueOf(qty * up)) %></td></tr>
    <%   }
       } %>
  </table>
  <hr>
  <table>
    <tr><td>Goods</td><td class="rt"><%= JspViewUtil.formatKrw(Integer.valueOf(goods)) %></td></tr>
    <tr><td>VAT incl.</td><td class="rt"><%= JspViewUtil.formatKrw(Integer.valueOf(vat)) %></td></tr>
    <tr><td>Shipping</td><td class="rt"><%= JspViewUtil.formatKrw(Integer.valueOf(ship)) %></td></tr>
    <tr class="tot"><td>TOTAL</td><td class="rt"><%= JspViewUtil.formatKrw(Integer.valueOf(total)) %> won</td></tr>
  </table>
  <hr>
  <div class="sub">Thank you for your purchase!</div>
</div>
<div class="noprint">
  <button onclick="window.print()">Print</button>
  &nbsp;<a href="/mypage/order?orderId=<%= oid %>">Back</a>
</div>
</body></html>
