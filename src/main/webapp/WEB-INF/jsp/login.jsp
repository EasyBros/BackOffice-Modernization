<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html><head><title>ShopMall</title><meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<%@ include file="/WEB-INF/jsp/inc/head.jsp" %></head><body>
<div id="wrap">
  <%@ include file="/WEB-INF/jsp/inc/top.jsp" %>
  <div id="main">

    <div class="panel" style="width:360px; margin:30px auto;">
      <div class="secttl">Login</div>

      <c:if test="${param.error == '1'}">
        <div class="msg err">No such member</div>
      </c:if>

      <form action="/login" method="post">
        <table class="form">
          <tr>
            <td class="lbl">Login ID</td>
            <td><input type="text" name="loginId" value=""></td>
          </tr>
          <tr>
            <td class="lbl">Password</td>
            <td><input type="text" name="password" value=""></td>
          </tr>
          <tr>
            <td class="lbl"></td>
            <td><input type="submit" class="btn-buy" value="Login"></td>
          </tr>
        </table>
      </form>
      <div style="color:#9aa; margin-top:8px;">try alice / bob / carol</div>
    </div>

    <div class="clear"></div>
  </div>
  <%@ include file="/WEB-INF/jsp/inc/footer.jsp" %>
</div></body></html>
