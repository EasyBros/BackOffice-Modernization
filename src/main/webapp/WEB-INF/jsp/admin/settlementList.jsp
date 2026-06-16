<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
         import="java.util.*, com.shopmall.common.util.JspViewUtil" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html><head><title>ShopMall Admin - Settlement</title><meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<%@ include file="/WEB-INF/jsp/inc/admin-head.jsp" %></head><body>
<div id="adm-wrap">
  <%@ include file="/WEB-INF/jsp/inc/admin-nav.jsp" %>
  <div id="adm-main">
    <div class="secttl">Run Settlement</div>
    <div class="panel">
      <form action="/admin/settlement/run" method="post">
        <table class="form">
          <tr>
            <td class="lbl">Period From</td>
            <td><input type="text" name="from" value="20000101" style="width:120px;"> (yyyyMMdd)</td>
          </tr>
          <tr>
            <td class="lbl">Period To</td>
            <td><input type="text" name="to" value="${today}" style="width:120px;"> (yyyyMMdd)</td>
          </tr>
          <tr>
            <td class="lbl">Seller</td>
            <td>
              <select name="sellerId">
                <option value="">(all sellers)</option>
                <c:forEach var="s" items="${sellers}">
                  <option value="${s.SELLER_ID}">${s.NAME} (${s.COMMISSION_RATE}%)</option>
                </c:forEach>
              </select>
            </td>
          </tr>
          <tr><td class="lbl"></td><td><button type="submit" class="btn-buy">Run Settlement</button></td></tr>
        </table>
      </form>
      <div style="color:#9aa; font-size:11px; margin-top:6px;">
        On-demand: gross - commission - PG fee - VAT withholding = net payout, persisted per seller.
      </div>
    </div>

    <div class="secttl">Sellers &amp; Commission</div>
    <div class="panel">
      <c:choose>
        <c:when test="${empty sellers}"><div class="empty">No sellers.</div></c:when>
        <c:otherwise>
          <table class="list">
            <tr><th>ID</th><th>Name</th><th>Commission %</th><th>Bank</th><th>Biz Reg No</th></tr>
            <c:forEach var="s" items="${sellers}">
              <tr>
                <td>${s.SELLER_ID}</td>
                <td>${s.NAME}</td>
                <td>${s.COMMISSION_RATE}</td>
                <td>${s.BANK_ACCOUNT}</td>
                <td>${s.BIZ_REG_NO}</td>
              </tr>
            </c:forEach>
          </table>
        </c:otherwise>
      </c:choose>
    </div>

    <div class="secttl">Settlements</div>
    <div class="panel">
      <c:choose>
        <c:when test="${empty settlements}"><div class="empty">No settlements yet. Run one above.</div></c:when>
        <c:otherwise>
          <table class="list">
            <tr><th>ID</th><th>Seller</th><th>Period</th><th>Gross</th><th>Commission</th>
                <th>PG Fee</th><th>VAT Wh.</th><th>Net Payout</th><th>Status</th><th>Payout Tid</th><th></th></tr>
            <%
              List settlements = (List) request.getAttribute("settlements");
              for (Object o : settlements) {
                Map r = (Map) o;
                long sid = ((Number) r.get("SETTLEMENT_ID")).longValue();
            %>
              <tr>
                <td><%= sid %></td>
                <td><%= r.get("SELLER_NAME") == null ? "" : r.get("SELLER_NAME") %></td>
                <td><%= r.get("PERIOD_FROM") %> ~ <%= r.get("PERIOD_TO") %></td>
                <td><%= JspViewUtil.formatKrw(r.get("GROSS_SALES")) %></td>
                <td><%= JspViewUtil.formatKrw(r.get("COMMISSION_AMT")) %></td>
                <td><%= JspViewUtil.formatKrw(r.get("PG_FEE")) %></td>
                <td><%= JspViewUtil.formatKrw(r.get("VAT_WITHHOLDING")) %></td>
                <td><%= JspViewUtil.formatKrw(r.get("NET_PAYOUT")) %></td>
                <td><%= r.get("STATUS") %></td>
                <td><%= r.get("PAYOUT_TID") %></td>
                <td><a class="btn-cart" href="/admin/settlement/<%= sid %>">Detail</a></td>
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
