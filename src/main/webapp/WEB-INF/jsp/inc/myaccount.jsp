<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<div id="side">
  <div class="box">
    <div class="ttl">My Account</div>
    <ul>
      <li><a href="/mypage">My Page</a></li>
      <li><a href="/mypage/orders" class="on">My Orders</a></li>
      <li><a href="/mypage/wishlist">Wishlist</a></li>
      <li><a href="/mypage/address">Address Book</a></li>
      <li><a href="/cart">Cart</a></li>
      <li><a href="/logout">Logout</a></li>
    </ul>
  </div>
  <div class="box">
    <div class="ttl">Customer Center</div>
    <ul>
      <li><a href="/notice">Notice</a></li>
      <li><a href="/faq">FAQ</a></li>
    </ul>
  </div>
</div>
