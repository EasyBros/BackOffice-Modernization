<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
         import="java.util.*" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html><head><title>ShopMall - Address Book</title><meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<%@ include file="/WEB-INF/jsp/inc/head.jsp" %>
<%@ include file="/WEB-INF/jsp/inc/order-styles.jsp" %></head><body>
<div id="wrap">
  <%@ include file="/WEB-INF/jsp/inc/top.jsp" %>
  <div id="main">
    <%@ include file="/WEB-INF/jsp/inc/myaccount.jsp" %>
    <div id="content">
      <div class="secttl">Address Book</div>

      <div class="panel">
        <div style="font-weight:bold; color:#2f5b8a; margin-bottom:8px;">Add Address</div>
        <form action="/mypage/address/add" method="post">
          <table class="form">
            <tr><td class="lbl">Label</td><td><input type="text" name="label" placeholder="Home / Office"></td></tr>
            <tr><td class="lbl">Recipient</td><td><input type="text" name="recipient"></td></tr>
            <tr><td class="lbl">Zipcode</td><td><input type="text" name="zipcode" maxlength="6" style="width:80px;"></td></tr>
            <tr><td class="lbl">Address</td><td><input type="text" name="address" style="width:80%;"></td></tr>
          </table>
          <div style="margin-top:8px;"><input type="submit" class="btn-buy" value="Save Address"></div>
        </form>
        <div style="margin-top:8px; color:#888; font-size:11px;">
          Saved addresses are a convenience only; checkout still asks for the shipping address explicitly.
        </div>
      </div>

      <%
         List addrs = (List) request.getAttribute("addresses");
         if (addrs == null || addrs.isEmpty()) {
      %>
        <div class="panel"><div class="empty">No saved addresses.</div></div>
      <%
         } else {
      %>
        <table class="list order-list">
          <tr><th>Label</th><th>Recipient</th><th>Zipcode</th><th>Address</th><th></th></tr>
          <%
             for (Object o : addrs) {
               Map row = (Map) o;
               long aid = row.get("ADDRESS_ID") == null ? 0L : ((Number) row.get("ADDRESS_ID")).longValue();
          %>
            <tr>
              <td><%= row.get("LABEL") == null ? "" : row.get("LABEL") %></td>
              <td><%= row.get("RECIPIENT") == null ? "" : row.get("RECIPIENT") %></td>
              <td><%= row.get("ZIPCODE") == null ? "" : row.get("ZIPCODE") %></td>
              <td><%= row.get("ADDRESS") == null ? "" : row.get("ADDRESS") %></td>
              <td>
                <form action="/mypage/address/remove" method="post" style="display:inline;">
                  <input type="hidden" name="addressId" value="<%= aid %>">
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
