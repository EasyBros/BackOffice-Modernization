<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<html><head><title>ShopMall</title><meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<%@ include file="/WEB-INF/jsp/inc/head.jsp" %></head><body>
<div id="wrap">
  <%@ include file="/WEB-INF/jsp/inc/top.jsp" %>
  <div id="main">

    <div class="secttl">Shopping Cart</div>

    <c:if test="${param.ordered == '1'}">
      <div class="msg ok">Order placed!</div>
    </c:if>
    <c:if test="${param.soldout == '1'}">
      <div class="msg err">Some item is out of stock</div>
    </c:if>

    <c:choose>
      <c:when test="${empty sessionScope.cart}">
        <div class="empty">Your cart is empty</div>
      </c:when>
      <c:otherwise>

        <c:set var="grandTotal" value="0" />

        <table class="list">
          <tr>
            <th>Product</th>
            <th>Option</th>
            <th>Unit Price</th>
            <th>Qty</th>
            <th>Line Total</th>
            <th>&nbsp;</th>
          </tr>
          <c:forEach var="item" items="${sessionScope.cart}" varStatus="st">
            <c:set var="lineTotal" value="${item.unitPrice * item.qty}" />
            <c:set var="grandTotal" value="${grandTotal + lineTotal}" />
            <tr>
              <td>${item.name}</td>
              <td>${item.optionName}</td>
              <td>${item.unitPrice} <span style="color:#888;">KRW</span></td>
              <td>${item.qty}</td>
              <td>${lineTotal} <span style="color:#888;">KRW</span></td>
              <td>
                <form action="/cart/remove" method="post" style="margin:0;">
                  <input type="hidden" name="idx" value="${st.index}">
                  <input type="submit" class="btn-cart" value="Remove">
                </form>
              </td>
            </tr>
          </c:forEach>
          <tr>
            <th colspan="4" style="text-align:right;">Grand Total</th>
            <th colspan="2" style="color:#d2461e;">${grandTotal} <span style="color:#888;font-weight:normal;">KRW</span></th>
          </tr>
        </table>

        <div style="margin-top:14px; text-align:right;">
          <form action="/cart/order" method="post" style="margin:0;">
            <input type="submit" class="btn-buy" value="Place Order">
          </form>
        </div>

      </c:otherwise>
    </c:choose>

    <div class="clear"></div>
  </div>
  <%@ include file="/WEB-INF/jsp/inc/footer.jsp" %>
</div></body></html>
