<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
         import="java.util.*, com.shopmall.common.util.JspViewUtil" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html><head><title>ShopMall Admin - Orders</title><meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<%@ include file="/WEB-INF/jsp/inc/admin-head.jsp" %></head><body>
<div id="adm-wrap">
  <%@ include file="/WEB-INF/jsp/inc/admin-nav.jsp" %>
  <div id="adm-main">
    <div class="secttl">Order Queue</div>
    <div class="panel">
      <c:choose>
        <c:when test="${empty orders}"><div class="empty">No orders yet.</div></c:when>
        <c:otherwise>
          <table class="list">
            <tr><th>Order</th><th>Member</th><th>Date</th><th>Status</th><th>Total</th><th>Actions</th></tr>
            <%
              List orders = (List) request.getAttribute("orders");
              for (Object o : orders) {
                Map r = (Map) o;
                long oid = ((Number) r.get("ORDER_ID")).longValue();
                int st = r.get("STATUS") == null ? 0 : ((Number) r.get("STATUS")).intValue();
            %>
              <tr>
                <td><%= oid %></td>
                <td><%= r.get("MEMBER_ID") %></td>
                <td><%= r.get("ORDER_DATE") %></td>
                <td><%= JspViewUtil.statusLabel(st) %></td>
                <td><%= JspViewUtil.formatKrw(r.get("TOTAL_PRICE")) %></td>
                <td>
                  <form action="/admin/orders/<%= oid %>/ship" method="post" style="display:inline;"><button class="btn-cart" type="submit">Ship</button></form>
                  <form action="/admin/orders/<%= oid %>/cancel" method="post" style="display:inline;"><button class="btn-cart" type="submit">Cancel</button></form>
                </td>
              </tr>
            <% } %>
          </table>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
  <div id="adm-footer">ShopMall Admin &middot; internal use only</div>
</div>
</body></html>
