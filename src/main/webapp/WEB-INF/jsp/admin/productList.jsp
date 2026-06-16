<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
         import="java.util.*, com.shopmall.common.util.JspViewUtil" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html><head><title>ShopMall Admin - Products</title><meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<%@ include file="/WEB-INF/jsp/inc/admin-head.jsp" %></head><body>
<div id="adm-wrap">
  <%@ include file="/WEB-INF/jsp/inc/admin-nav.jsp" %>
  <div id="adm-main">
    <div class="secttl">Products (on-sale: ${onSaleCount})</div>
    <div style="margin-bottom:10px;"><a class="btn-buy" href="/admin/products/new">+ New Product</a></div>
    <div class="panel">
      <c:choose>
        <c:when test="${empty products}"><div class="empty">No products.</div></c:when>
        <c:otherwise>
          <table class="list">
            <tr><th>ID</th><th>Name</th><th>Category</th><th>Price</th><th>Status</th><th>Actions</th></tr>
            <c:forEach var="p" items="${products}">
              <tr>
                <td>${p.productId}</td>
                <td>${p.name}</td>
                <td>${p.category}</td>
                <td><%= JspViewUtil.formatKrw(((com.shopmall.vo.ProductVO)pageContext.findAttribute("p")).getPrice()) %></td>
                <td>${p.status}</td>
                <td>
                  <a class="btn-cart" href="/admin/products/${p.productId}/edit">Edit</a>
                  <form action="/admin/products/${p.productId}/soldout" method="post" style="display:inline;">
                    <button type="submit" class="btn-cart">Sold Out</button>
                  </form>
                </td>
              </tr>
            </c:forEach>
          </table>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
  <div id="adm-footer">ShopMall Admin &middot; internal use only</div>
</div>
</body></html>
