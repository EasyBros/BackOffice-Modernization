<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
         import="java.util.*, com.shopmall.common.util.JspViewUtil, com.shopmall.common.util.DateUtil, com.shopmall.common.Constants" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html><head><title>ShopMall - Request Return</title><meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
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
         List items = (List) order.get("items");
         // status decode inline — RETURNED(5) arm mirrors JspViewUtil.statusLabel (C6 scattered label)
         String label;
         switch (status) {
             case 1:  label = "PLACED"; break;
             case 2:  label = "PAID"; break;
             case 3:  label = "SHIPPED"; break;
             case 4:  label = "CANCELLED"; break;
             case 5:  label = "RETURNED"; break;
             default: label = "UNKNOWN";
         }
         // IN-VIEW 7-day window calc (same business meaning as Return.checkEligibility's SQL CASE — C3 scattered).
         // deadline = order_date + RETURN_WINDOW_DAYS; expired if deadline < today.
         String deadline = DateUtil.addDays(odate, Constants.RETURN_WINDOW_DAYS);
         boolean windowExpired = DateUtil.isExpired(deadline);
         boolean alreadyReturned = status >= Constants.STATUS_RETURNED;
         boolean refundable = (status == Constants.STATUS_PAID) && !windowExpired && !alreadyReturned;
         int estRefund = persistedTotal;   // estimated refund = the charged total (truth-source)
      %>
      <div class="secttl">Request Return &middot; Order #<%= oid %></div>
      <div class="panel">
        <table class="form">
          <tr><td class="lbl">Order Date</td><td><%= odate %> (<%= JspViewUtil.daysAgo(odate) %>)</td></tr>
          <tr><td class="lbl">Status</td><td><b><%= label %></b></td></tr>
          <tr><td class="lbl">Return Window</td><td>until <b><%= deadline %></b>
              (<%= Constants.RETURN_WINDOW_DAYS %>-day policy<%= windowExpired ? ", EXPIRED" : "" %>)</td></tr>
          <tr><td class="lbl">Estimated Refund</td><td><b><%= JspViewUtil.formatKrw(Integer.valueOf(estRefund)) %></b> won</td></tr>
        </table>
      </div>

      <table class="list order-list">
        <tr><th>Product</th><th>Option</th><th>Qty</th><th>Unit</th></tr>
        <%
           if (items != null) {
             for (Object it : items) {
               Map line = (Map) it;
               int qty = line.get("QTY") == null ? 0 : ((Number) line.get("QTY")).intValue();
               int up = line.get("UNIT_PRICE") == null ? 0 : ((Number) line.get("UNIT_PRICE")).intValue();
        %>
          <tr>
            <td><%= line.get("PRODUCT_NAME") %></td>
            <td><%= line.get("OPTION_NAME") %></td>
            <td><%= qty %></td>
            <td><%= JspViewUtil.formatKrw(Integer.valueOf(up)) %></td>
          </tr>
        <%   }
           } %>
      </table>

      <div class="panel" style="margin-top:12px;">
        <% if (refundable) { %>
          <p>Full return only. Your refund will be cancelled on the original payment, stock re-added,
             and points reversed.</p>
          <textarea id="reason" rows="3" style="width:100%;" placeholder="Reason for return (optional)"></textarea>
          <div style="margin-top:10px;">
            <button class="btn-buy" onclick="submitReturn()">Submit Return</button>
            &nbsp;<a href="/mypage/order?orderId=<%= oid %>" class="btn-cart" style="text-decoration:none;">Cancel</a>
          </div>
        <% } else { %>
          <div class="msg err">
            This order is not returnable
            (<%= alreadyReturned ? "already returned" : (windowExpired ? "return window expired" : "not in a refundable state") %>).
          </div>
          <a href="/mypage/order?orderId=<%= oid %>" class="btn-cart" style="text-decoration:none;">Back</a>
        <% } %>
      </div>
    </div>
    <div class="clear"></div>
  </div>
  <%@ include file="/WEB-INF/jsp/inc/footer.jsp" %>
</div>
<script type="text/javascript">
function submitReturn() {
  var reason = document.getElementById('reason').value;
  var xhr = new XMLHttpRequest();
  xhr.open('POST', '/api/orders/<%= oid %>/return', true);
  xhr.setRequestHeader('Content-Type', 'application/json');
  xhr.onreadystatechange = function() {
    if (xhr.readyState === 4) {
      if (xhr.status === 200) {
        alert('Return submitted: ' + xhr.responseText);
        window.location.href = '/mypage/orders';
      } else {
        alert('Return failed (HTTP ' + xhr.status + '): ' + xhr.responseText);
      }
    }
  };
  xhr.send(JSON.stringify({ reason: reason }));
}
</script>
</body></html>
