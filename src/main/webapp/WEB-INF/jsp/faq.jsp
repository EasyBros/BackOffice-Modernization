<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html><head><title>ShopMall</title><meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<%@ include file="/WEB-INF/jsp/inc/head.jsp" %></head><body>
<div id="wrap">
  <%@ include file="/WEB-INF/jsp/inc/top.jsp" %>
  <div id="main">
    <%@ include file="/WEB-INF/jsp/inc/side.jsp" %>
    <div id="content">
      <div class="panel">
        <div class="secttl">FAQ</div>

        <table class="list">
          <tr>
            <th>Question &amp; Answer</th>
          </tr>
          <tr>
            <td>
              <b>Q. How do I place an order?</b><br>
              A. Add the products you want to your cart, then go to the cart and click Checkout. You will be asked to confirm your shipping address and payment method before the order is placed.
            </td>
          </tr>
          <tr>
            <td>
              <b>Q. How long does shipping take?</b><br>
              A. Standard delivery takes 2&ndash;4 business days after your order is confirmed. Orders placed on weekends or holidays are processed on the next business day.
            </td>
          </tr>
          <tr>
            <td>
              <b>Q. Can I return or exchange an item?</b><br>
              A. Yes. You may request a return or exchange within 7 days of delivery, provided the item is unused and in its original packaging. Please contact Customer Center to start the process.
            </td>
          </tr>
          <tr>
            <td>
              <b>Q. How do reward points work?</b><br>
              A. You earn points on eligible purchases, and the points are added to your account after the order is completed. You can use your points as a discount when checking out a future order.
            </td>
          </tr>
          <tr>
            <td>
              <b>Q. Do I need a membership to shop?</b><br>
              A. You can browse products as a guest, but you must sign in with a member account to place an order, earn points, and track your order history.
            </td>
          </tr>
        </table>
      </div>
    </div>
    <div class="clear"></div>
  </div>
  <%@ include file="/WEB-INF/jsp/inc/footer.jsp" %>
</div></body></html>
