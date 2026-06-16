<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html><head><title>ShopMall</title><meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<%@ include file="/WEB-INF/jsp/inc/head.jsp" %></head><body>
<div id="wrap">
  <%@ include file="/WEB-INF/jsp/inc/top.jsp" %>
  <div id="main">

    <div class="panel" style="width:360px; margin:30px auto;">
      <div class="secttl">Join</div>

      <form action="/join" method="post">
        <table class="form">
          <tr>
            <td class="lbl">Login ID</td>
            <td><input type="text" name="loginId" value=""></td>
          </tr>
          <tr>
            <td class="lbl">Name</td>
            <td><input type="text" name="name" value=""></td>
          </tr>
          <tr>
            <td class="lbl"></td>
            <td><input type="submit" class="btn-buy" value="Join"></td>
          </tr>
        </table>
      </form>
    </div>

    <div class="clear"></div>
  </div>
  <%@ include file="/WEB-INF/jsp/inc/footer.jsp" %>
</div></body></html>
