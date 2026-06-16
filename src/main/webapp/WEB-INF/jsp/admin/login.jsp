<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html><head><title>ShopMall Admin - Login</title><meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<%@ include file="/WEB-INF/jsp/inc/admin-head.jsp" %></head><body>
<div id="adm-wrap">
  <div id="adm-header"><h1><a href="/admin/login">ShopMall &middot; Back Office</a></h1></div>
  <div id="adm-main">
    <div class="secttl">Administrator Login</div>
    <c:if test="${param.error == '1'}"><div class="msg err">Unknown admin login id.</div></c:if>
    <div class="panel" style="width:380px;">
      <form action="/admin/login" method="post">
        <table class="form">
          <tr><td class="lbl">Login ID</td><td><input type="text" name="loginId" value="" style="width:180px;"></td></tr>
          <tr><td class="lbl">Password</td><td><input type="password" name="password" value="" style="width:180px;"></td></tr>
          <tr><td class="lbl"></td><td><button type="submit" class="btn-buy">Sign In</button></td></tr>
        </table>
      </form>
      <div style="color:#9aa; font-size:11px; margin-top:6px;">Demo: try <b>admin</b> / <b>staff1</b> (password not checked).</div>
    </div>
  </div>
  <div id="adm-footer">ShopMall Admin &middot; internal use only</div>
</div>
</body></html>
