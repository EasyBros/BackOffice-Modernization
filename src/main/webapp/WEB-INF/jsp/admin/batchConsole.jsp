<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
         import="java.util.*, com.shopmall.common.util.JspViewUtil" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html><head><title>ShopMall Admin - Batch Console</title><meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<%@ include file="/WEB-INF/jsp/inc/admin-head.jsp" %></head><body>
<div id="adm-wrap">
  <%@ include file="/WEB-INF/jsp/inc/admin-nav.jsp" %>
  <div id="adm-main">
    <div class="secttl">Nightly Batch Jobs (on-demand trigger)</div>
    <div class="panel">
      <div style="color:#9aa; font-size:11px; margin-bottom:8px;">
        Scheduled nightly 03:00-04:15. Trigger here on demand to smoke a job without waiting for cron.
        (grade/point/coupon/stock changes are a POST-BATCH regression, separate from the fresh-boot baseline.)
      </div>
      <table class="list">
        <tr><th>Job</th><th>Schedule (cron)</th><th>Trigger</th></tr>
        <tr><td>Grade Recompute</td><td>0 0 3 * * *</td>
            <td><form action="/admin/batch/grade/run" method="post"><button type="submit" class="btn-buy">Run</button></form></td></tr>
        <tr><td>Point Expiry</td><td>0 10 3 * * *</td>
            <td><form action="/admin/batch/point/run" method="post"><button type="submit" class="btn-buy">Run</button></form></td></tr>
        <tr><td>Coupon Expiry</td><td>0 20 3 * * *</td>
            <td><form action="/admin/batch/coupon/run" method="post"><button type="submit" class="btn-buy">Run</button></form></td></tr>
        <tr><td>Low Stock Alert</td><td>0 30 3 * * *</td>
            <td><form action="/admin/batch/lowstock/run" method="post"><button type="submit" class="btn-buy">Run</button></form></td></tr>
        <tr><td>Settlement Close</td><td>0 40 3 * * *</td>
            <td><form action="/admin/batch/settlement/run" method="post"><button type="submit" class="btn-buy">Run</button></form></td></tr>
        <tr><td>Notification Retry</td><td>0 50 3 * * *</td>
            <td><form action="/admin/batch/notify-retry/run" method="post"><button type="submit" class="btn-buy">Run</button></form></td></tr>
        <tr><td>PG Reconcile</td><td>0 0 4 * * *</td>
            <td><form action="/admin/batch/pg-reconcile/run" method="post"><button type="submit" class="btn-buy">Run</button></form></td></tr>
        <tr><td>ERP Stock Feed</td><td>0 15 4 * * *</td>
            <td><form action="/admin/batch/erp-feed/run" method="post"><button type="submit" class="btn-buy">Run</button></form></td></tr>
      </table>
    </div>

    <div class="secttl">Batch Job Log</div>
    <div class="panel">
      <c:choose>
        <c:when test="${empty jobLogs}"><div class="empty">No batch runs yet. Trigger a job above.</div></c:when>
        <c:otherwise>
          <table class="list">
            <tr><th>ID</th><th>Job</th><th>Status</th><th>Started</th><th>Detail</th></tr>
            <%
              List jobLogs = (List) request.getAttribute("jobLogs");
              for (Object o : jobLogs) {
                Map r = (Map) o;
            %>
              <tr>
                <td><%= r.get("JOB_LOG_ID") %></td>
                <td><%= r.get("JOB_NAME") %></td>
                <td><%= r.get("STATUS") %></td>
                <td><%= r.get("STARTED_AT") %></td>
                <td><%= r.get("DETAIL") == null ? "" : r.get("DETAIL") %></td>
              </tr>
            <% } %>
          </table>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
  <div id="adm-footer">ShopMall Admin &middot; internal use only</div>
</div>
</body></html>
