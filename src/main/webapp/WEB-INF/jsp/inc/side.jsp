<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<div id="side">
  <div class="box">
    <div class="ttl">Categories</div>
    <ul>
      <c:forEach var="cat" items="${categories}">
        <li><a href="/shop/products?category=${cat}" class="${cat == category ? 'on' : ''}">${cat}</a></li>
      </c:forEach>
    </ul>
  </div>
  <div class="box">
    <div class="ttl">Customer Center</div>
    <ul>
      <li><a href="/notice">Notice</a></li>
      <li><a href="/faq">FAQ</a></li>
      <li><a href="/notice">1588-0000</a></li>
    </ul>
  </div>
</div>
