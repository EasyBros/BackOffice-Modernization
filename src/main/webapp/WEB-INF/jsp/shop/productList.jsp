<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page import="java.util.List" %>
<html>
<head>
<title>ShopMall - Products</title>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<%@ include file="/WEB-INF/jsp/inc/head.jsp" %>
<style type="text/css"> #goods { margin-left:166px; } </style>
</head>
<body>
<div id="wrap">

  <%@ include file="/WEB-INF/jsp/inc/top.jsp" %>

  <div id="main">

    <%@ include file="/WEB-INF/jsp/inc/side.jsp" %>

    <div id="goods">
      <%-- legacy mix of scriptlet + JSTL --%>
      <% int cnt = ((List) request.getAttribute("products")).size(); %>
      <div class="secttl">
        <c:choose>
          <c:when test="${not empty keyword}">Search: "<c:out value='${keyword}'/>"</c:when>
          <c:when test="${not empty category}">${category}</c:when>
          <c:otherwise>All Products</c:otherwise>
        </c:choose>
        &nbsp;(<%= cnt %> items)
      </div>

      <%-- additive: Recommended mini-section, rendered from CatalogBiz output --%>
      <%-- 'recommended' comes from CatalogBiz.getRecommended(); 'catalogResults' from buildAndSearch(). --%>
      <c:if test="${not empty recommended}">
        <div class="reco">
          <div class="reco-ttl">Recommended (${recommendedCount} of ${catalogResultCount})</div>
          <ul class="reco-list">
            <c:forEach var="r" items="${recommended}">
              <li class="reco-item">
                <a href="/shop/product?id=${r.productId}">${r.name}</a>
                <span class="reco-pr">${r.price} KRW</span>
              </li>
            </c:forEach>
          </ul>
        </div>
      </c:if>

      <c:choose>
        <c:when test="${productCount == 0}">
          <div class="empty">No products found.</div>
        </c:when>
        <c:otherwise>
          <c:forEach var="p" items="${products}">
            <div class="card">
              <div class="thumb"><a href="/shop/product?id=${p.productId}">${p.category}</a></div>
              <div class="nm"><a href="/shop/product?id=${p.productId}">${p.name}</a></div>
              <div class="pr">${p.price}<span class="won"> KRW</span>
                <a href="/shop/product?id=${p.productId}"><input type="button" class="buy" value="BUY"></a>
              </div>
              <div class="by">by ${p.sellerName}</div>
            </div>
          </c:forEach>
        </c:otherwise>
      </c:choose>
      <div class="clear"></div>
    </div>

    <div class="clear"></div>
  </div>

  <%@ include file="/WEB-INF/jsp/inc/footer.jsp" %>

</div>
</body>
</html>
