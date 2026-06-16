<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<div id="adm-header">
  <div class="who">
    <c:if test="${not empty sessionScope.adminUser}">
      <b>${sessionScope.adminUser.name}</b> (${sessionScope.adminUser.role}) &nbsp;|&nbsp;
      <a href="/admin/logout">Logout</a>
    </c:if>
  </div>
  <h1><a href="/admin/dashboard">ShopMall &middot; Back Office</a></h1>
</div>
<div id="adm-nav">
  <a href="/admin/dashboard" class="${navTab == 'dashboard' ? 'on' : ''}">Dashboard</a>
  <a href="/admin/products" class="${navTab == 'products' ? 'on' : ''}">Products</a>
  <a href="/admin/orders" class="${navTab == 'orders' ? 'on' : ''}">Orders</a>
  <a href="/admin/settlement" class="${navTab == 'settlement' ? 'on' : ''}">Settlement</a>
  <a href="/admin/batch" class="${navTab == 'batch' ? 'on' : ''}">Batch</a>
</div>
