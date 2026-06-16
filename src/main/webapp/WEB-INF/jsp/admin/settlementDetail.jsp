<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
         import="java.util.*, com.shopmall.common.util.JspViewUtil" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html><head><title>ShopMall Admin - Settlement Detail</title><meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<%@ include file="/WEB-INF/jsp/inc/admin-head.jsp" %></head><body>
<div id="adm-wrap">
  <%@ include file="/WEB-INF/jsp/inc/admin-nav.jsp" %>
  <div id="adm-main">
    <%
      Map st = (Map) request.getAttribute("settlement");
    %>
    <c:choose>
      <c:when test="${empty settlement}">
        <div class="secttl">Settlement</div>
        <div class="panel"><div class="empty">Settlement not found.</div></div>
      </c:when>
      <c:otherwise>
        <div class="secttl">Settlement #${settlement.SETTLEMENT_ID} &middot; ${settlement.SELLER_NAME}</div>
        <div class="panel">
          <div>
            <div class="kpi"><div class="k-lbl">Gross Sales</div><div class="k-val"><%= JspViewUtil.formatKrw(st.get("GROSS_SALES")) %></div></div>
            <div class="kpi"><div class="k-lbl">Commission</div><div class="k-val"><%= JspViewUtil.formatKrw(st.get("COMMISSION_AMT")) %></div></div>
            <div class="kpi"><div class="k-lbl">PG Fee</div><div class="k-val"><%= JspViewUtil.formatKrw(st.get("PG_FEE")) %></div></div>
            <div class="kpi"><div class="k-lbl">VAT Withholding</div><div class="k-val"><%= JspViewUtil.formatKrw(st.get("VAT_WITHHOLDING")) %></div></div>
            <div class="kpi"><div class="k-lbl">Net Payout</div><div class="k-val"><%= JspViewUtil.formatKrw(st.get("NET_PAYOUT")) %></div></div>
          </div>
          <div style="clear:both; margin-top:8px;">
            Period: ${settlement.PERIOD_FROM} ~ ${settlement.PERIOD_TO} &nbsp;|&nbsp;
            Status: <b>${settlement.STATUS}</b> &nbsp;|&nbsp; Payout Tid: ${settlement.PAYOUT_TID}
          </div>
          <div style="margin-top:8px;">
            <a class="btn-cart" href="/admin/settlement/${settlement.SETTLEMENT_ID}/invoice.xml">Tax Invoice (XML) &raquo;</a>
            &nbsp;<a class="btn-cart" href="/admin/settlement">Back to list</a>
          </div>
        </div>

        <div class="secttl">Settlement Lines</div>
        <div class="panel">
          <c:choose>
            <c:when test="${empty lines}"><div class="empty">No lines.</div></c:when>
            <c:otherwise>
              <table class="list">
                <tr><th>Line ID</th><th>Order</th><th>Line Gross</th><th>Line Commission</th></tr>
                <%
                  List lines = (List) request.getAttribute("lines");
                  for (Object o : lines) {
                    Map r = (Map) o;
                %>
                  <tr>
                    <td><%= r.get("SETTLEMENT_LINE_ID") %></td>
                    <td><%= r.get("ORDER_ID") %></td>
                    <td><%= JspViewUtil.formatKrw(r.get("LINE_GROSS")) %></td>
                    <td><%= JspViewUtil.formatKrw(r.get("LINE_COMMISSION")) %></td>
                  </tr>
                <% } %>
              </table>
            </c:otherwise>
          </c:choose>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
  <div id="adm-footer">ShopMall Admin &middot; internal use only</div>
</div>
</body></html>
