<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
         import="java.util.*, com.shopmall.common.util.JspViewUtil" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html><head><title>ShopMall - Wishlist</title><meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<%@ include file="/WEB-INF/jsp/inc/head.jsp" %>
<%@ include file="/WEB-INF/jsp/inc/order-styles.jsp" %></head><body>
<div id="wrap">
  <%@ include file="/WEB-INF/jsp/inc/top.jsp" %>
  <div id="main">
    <%@ include file="/WEB-INF/jsp/inc/myaccount.jsp" %>
    <div id="content">
      <div class="secttl">My Wishlist</div>
      <%
         List wl = (List) request.getAttribute("wishlist");
         if (wl == null || wl.isEmpty()) {
      %>
        <div class="panel"><div class="empty">Your wishlist is empty.</div></div>
      <%
         } else {
      %>
        <table class="list order-list">
          <tr><th>Product</th><th>Saved Price</th><th>Current Price</th><th>Price Drop</th><th></th></tr>
          <%
             for (Object o : wl) {
               Map row = (Map) o;
               long pid = row.get("PRODUCT_ID") == null ? 0L : ((Number) row.get("PRODUCT_ID")).longValue();
               long wid = row.get("WISHLIST_ID") == null ? 0L : ((Number) row.get("WISHLIST_ID")).longValue();
               String name = String.valueOf(row.get("NAME"));
               int snapshot = row.get("SNAPSHOT_PRICE") == null ? 0 : ((Number) row.get("SNAPSHOT_PRICE")).intValue();
               int current = row.get("currentPrice") == null ? snapshot : ((Number) row.get("currentPrice")).intValue();
               boolean dropped = Boolean.TRUE.equals(row.get("priceDropped"));
               int drop = row.get("dropAmount") == null ? 0 : ((Number) row.get("dropAmount")).intValue();
          %>
            <tr>
              <td><a href="/shop/product?id=<%= pid %>"><%= name %></a></td>
              <td><%= JspViewUtil.formatKrw(Integer.valueOf(snapshot)) %></td>
              <td><%= JspViewUtil.formatKrw(Integer.valueOf(current)) %></td>
              <td>
                <% if (dropped) { %>
                  <span class="msg ok" style="padding:2px 6px;">Price drop! -<%= JspViewUtil.formatKrw(Integer.valueOf(drop)) %></span>
                <% } else { %>
                  -
                <% } %>
              </td>
              <td>
                <form action="/mypage/wishlist/remove" method="post" style="display:inline;">
                  <input type="hidden" name="wishlistId" value="<%= wid %>">
                  <input type="submit" class="btn-cart" value="Remove">
                </form>
              </td>
            </tr>
          <%   } %>
        </table>
      <%   } %>
      <div style="margin-top:12px;"><a href="/mypage" class="btn-cart" style="text-decoration:none;">Back to My Page</a></div>
    </div>
    <div class="clear"></div>
  </div>
  <%@ include file="/WEB-INF/jsp/inc/footer.jsp" %>
</div></body></html>
