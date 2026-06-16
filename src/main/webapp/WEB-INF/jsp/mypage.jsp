<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html><head><title>ShopMall</title><meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<%@ include file="/WEB-INF/jsp/inc/head.jsp" %></head><body>
<div id="wrap">
  <%@ include file="/WEB-INF/jsp/inc/top.jsp" %>
  <div id="main">

    <div class="panel" style="width:420px; margin:30px auto;">
      <div class="secttl">My Page</div>

      <table class="form">
        <tr>
          <td class="lbl">Name</td>
          <td><b>${member.NAME}</b></td>
        </tr>
        <tr>
          <td class="lbl">Login ID</td>
          <td>${member.LOGIN_ID}</td>
        </tr>
        <tr>
          <td class="lbl">Grade</td>
          <td>${member.GRADE}</td>
        </tr>
        <tr>
          <td class="lbl">Point</td>
          <td>${member.POINT}</td>
        </tr>
      </table>

      <div style="margin-top:12px;">
        <a href="/mypage/orders" class="btn-cart" style="text-decoration:none;">My Orders</a>
        &nbsp;
        <a href="/mypage/wishlist" class="btn-cart" style="text-decoration:none;">Wishlist</a>
        &nbsp;
        <a href="/mypage/address" class="btn-cart" style="text-decoration:none;">Address Book</a>
        &nbsp;
        <a href="/cart" class="btn-cart" style="text-decoration:none;">Cart</a>
        &nbsp;
        <a href="/logout" class="btn-cart" style="text-decoration:none;">Logout</a>
      </div>
    </div>

    <%-- Phase 2 (C): additive summary panels (wishlist with price-drop / recently viewed). Member panel above unchanged. --%>
    <div class="panel" style="width:420px; margin:0 auto 30px auto;">
      <div class="secttl">Wishlist</div>
      <c:choose>
        <c:when test="${empty wishlist}">
          <div class="empty">Your wishlist is empty.</div>
        </c:when>
        <c:otherwise>
          <table class="list">
            <tr><th>Product</th><th>Price Drop</th></tr>
            <c:forEach var="w" items="${wishlist}">
              <tr>
                <td><a href="/shop/product?id=${w.PRODUCT_ID}">${w.NAME}</a></td>
                <td><c:choose><c:when test="${w.priceDropped}">Price drop! -${w.dropAmount}</c:when><c:otherwise>-</c:otherwise></c:choose></td>
              </tr>
            </c:forEach>
          </table>
        </c:otherwise>
      </c:choose>
      <div class="secttl" style="margin-top:14px;">Recently Viewed</div>
      <c:choose>
        <c:when test="${empty recentViews}">
          <div class="empty">No recently viewed products.</div>
        </c:when>
        <c:otherwise>
          <ul style="list-style:none; margin:0; padding:0;">
            <c:forEach var="rv" items="${recentViews}">
              <li><a href="/shop/product?id=${rv.PRODUCT_ID}">${rv.NAME}</a></li>
            </c:forEach>
          </ul>
        </c:otherwise>
      </c:choose>
    </div>

    <div class="clear"></div>
  </div>
  <%@ include file="/WEB-INF/jsp/inc/footer.jsp" %>
</div></body></html>
