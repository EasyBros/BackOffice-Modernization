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
        <div class="secttl">Notice</div>
        <table class="list">
          <tr>
            <th style="width:120px;">Date</th>
            <th>Title</th>
          </tr>
          <tr>
            <td>2012-12-20</td>
            <td>Holiday Shipping Schedule &mdash; orders placed after Dec 22 will ship after the New Year break.</td>
          </tr>
          <tr>
            <td>2012-11-15</td>
            <td>New Arrivals are in! Browse the latest seasonal products across all categories.</td>
          </tr>
          <tr>
            <td>2012-10-03</td>
            <td>Scheduled Service Maintenance on Oct 5, 02:00&ndash;04:00. The site may be briefly unavailable.</td>
          </tr>
          <tr>
            <td>2012-09-01</td>
            <td>Welcome to ShopMall! Our online store is now open. Thank you for visiting.</td>
          </tr>
        </table>
      </div>
    </div>
    <div class="clear"></div>
  </div>
  <%@ include file="/WEB-INF/jsp/inc/footer.jsp" %>
</div></body></html>
