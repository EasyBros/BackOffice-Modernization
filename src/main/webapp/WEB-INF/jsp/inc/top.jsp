<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%-- cart item count from session --%>
<c:set var="cartCount" value="0"/>
<c:if test="${not empty sessionScope.cart}"><c:set var="cartCount" value="${fn:length(sessionScope.cart)}"/></c:if>

<div id="util">
  <c:choose>
    <c:when test="${not empty sessionScope.loginMember}">
      Welcome, <b>${sessionScope.loginMember.name}</b>! &nbsp;|&nbsp;
      <a href="/mypage">My Page</a> &nbsp;|&nbsp;
      <a href="/mypage/orders">My Orders</a> &nbsp;|&nbsp;
      <a href="/cart">Cart (${cartCount})</a> &nbsp;|&nbsp;
      <a href="/logout">Logout</a>
    </c:when>
    <c:otherwise>
      Welcome, Guest! &nbsp;|&nbsp;
      <a href="/login">Login</a> &nbsp;|&nbsp;
      <a href="/join">Join</a> &nbsp;|&nbsp;
      <a href="/cart">Cart (${cartCount})</a>
    </c:otherwise>
  </c:choose>
</div>

<div id="header">
  <div class="searchbox">
    <form action="/shop/products" method="get">
      <input type="text" name="keyword" value="<c:out value='${keyword}'/>">
      <input type="submit" class="btn" value="Search">
    </form>
  </div>
  <h1><a href="/">Shop<span class="cart">Mall</span></a></h1>
  <div class="tagline">Your Everyday Online Store &middot; since 2012</div>
</div>

<div id="nav">
  <a href="/">HOME</a>
  <c:forEach var="cat" items="${categories}">
    <a href="/shop/products?category=${cat}" class="${cat == category ? 'on' : ''}">${cat}</a>
  </c:forEach>
  <a href="/api/products">API</a>
</div>
