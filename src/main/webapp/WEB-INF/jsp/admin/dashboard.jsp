<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
         import="java.util.*, com.shopmall.common.util.JspViewUtil" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html><head><title>ShopMall Admin - Dashboard</title><meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<%@ include file="/WEB-INF/jsp/inc/admin-head.jsp" %></head><body>
<div id="adm-wrap">
  <%@ include file="/WEB-INF/jsp/inc/admin-nav.jsp" %>
  <div id="adm-main">
    <div class="secttl">Sales Dashboard</div>

    <div>
      <div class="kpi"><div class="k-lbl">Total Revenue (PAID)</div><div class="k-val"><%= JspViewUtil.formatKrw(request.getAttribute("kpiTotalRevenue")) %></div></div>
      <div class="kpi"><div class="k-lbl">Total Orders</div><div class="k-val"><%= JspViewUtil.formatKrw(request.getAttribute("kpiTotalOrders")) %></div></div>
      <div class="kpi"><div class="k-lbl">Avg Ticket</div><div class="k-val"><%= JspViewUtil.formatKrw(request.getAttribute("kpiAvgTicket")) %></div></div>
    </div>
    <div style="clear:both; margin:6px 0 14px 0;"><a href="/admin/reports/export.xml">Export category report as XML &raquo;</a></div>

    <%
      List byCategory = (List) request.getAttribute("byCategory");
      long maxRev = 1;
      if (byCategory != null) for (Object o : byCategory) {
        Map r = (Map) o; Object rv = r.get("REVENUE");
        long v = rv == null ? 0 : ((Number) rv).longValue(); if (v > maxRev) maxRev = v;
      }
    %>

    <div class="secttl">Sales by Category</div>
    <div class="panel">
      <c:choose>
        <c:when test="${empty byCategory}"><div class="empty">No paid sales yet. Place an order to populate the dashboard.</div></c:when>
        <c:otherwise>
          <table class="list"><tr><th>Category</th><th>Units</th><th>Revenue</th><th style="width:300px;">Share</th></tr>
          <%
            for (Object o : byCategory) {
              Map r = (Map) o;
              long rev = r.get("REVENUE") == null ? 0 : ((Number) r.get("REVENUE")).longValue();
              int pct = (int) (rev * 280 / maxRev);
          %>
            <tr>
              <td><%= r.get("CATEGORY") %></td>
              <td><%= JspViewUtil.formatKrw(r.get("UNITS")) %></td>
              <td><%= JspViewUtil.formatKrw(r.get("REVENUE")) %></td>
              <td><span class="bar" style="width:<%= pct %>px;"></span></td>
            </tr>
          <% } %>
          </table>
        </c:otherwise>
      </c:choose>
    </div>

    <div class="secttl">Sales by Grade</div>
    <div class="panel">
      <c:choose>
        <c:when test="${empty byGrade}"><div class="empty">No data.</div></c:when>
        <c:otherwise>
          <table class="list"><tr><th>Grade</th><th>Orders</th><th>Revenue</th></tr>
          <c:forEach var="r" items="${byGrade}">
            <tr><td>${r.GRADE}</td><td>${r.ORDER_CNT}</td><td><%-- formatted below --%>
              <%= JspViewUtil.formatKrw(((Map)pageContext.findAttribute("r")).get("REVENUE")) %></td></tr>
          </c:forEach>
          </table>
        </c:otherwise>
      </c:choose>
    </div>

    <div class="secttl">Sales by Pay Method</div>
    <div class="panel">
      <c:choose>
        <c:when test="${empty byPayMethod}"><div class="empty">No data.</div></c:when>
        <c:otherwise>
          <table class="list"><tr><th>Pay Method</th><th>Orders</th><th>Revenue</th></tr>
          <c:forEach var="r" items="${byPayMethod}">
            <tr><td>${r.PAY_METHOD}</td><td>${r.ORDER_CNT}</td>
              <td><%= JspViewUtil.formatKrw(((Map)pageContext.findAttribute("r")).get("REVENUE")) %></td></tr>
          </c:forEach>
          </table>
        </c:otherwise>
      </c:choose>
    </div>

    <div class="secttl">Top Spenders</div>
    <div class="panel">
      <c:choose>
        <c:when test="${empty topSpenders}"><div class="empty">No data.</div></c:when>
        <c:otherwise>
          <table class="list"><tr><th>Member</th><th>Name</th><th>Spend</th></tr>
          <c:forEach var="r" items="${topSpenders}">
            <tr><td>${r.MEMBER_ID}</td><td>${r.NAME}</td>
              <td><%= JspViewUtil.formatKrw(((Map)pageContext.findAttribute("r")).get("SPEND")) %></td></tr>
          </c:forEach>
          </table>
        </c:otherwise>
      </c:choose>
    </div>

    <div class="secttl">Monthly Revenue</div>
    <div class="panel">
      <c:choose>
        <c:when test="${empty monthly}"><div class="empty">No data.</div></c:when>
        <c:otherwise>
          <table class="list"><tr><th>Month</th><th>Orders</th><th>Revenue</th></tr>
          <c:forEach var="r" items="${monthly}">
            <tr><td>${r.YM}</td><td>${r.CNT}</td>
              <td><%= JspViewUtil.formatKrw(((Map)pageContext.findAttribute("r")).get("REVENUE")) %></td></tr>
          </c:forEach>
          </table>
        </c:otherwise>
      </c:choose>
    </div>

  </div>
  <div id="adm-footer">ShopMall Admin &middot; internal use only</div>
</div>
</body></html>
