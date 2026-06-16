<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<html><head><title>500 Server Error - ShopMall</title><meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<style type="text/css">
  body { font-family:Verdana,sans-serif; font-size:13px; color:#444; padding:40px 60px; background:#eef2f6; }
  .code { font-size:48px; color:#c62828; font-weight:bold; }
  pre { background:#fff; border:1px solid #f5b1ab; padding:10px; font-size:11px; color:#822; overflow:auto; }
</style></head><body>
  <div class="code">500</div>
  <p>Something went wrong while processing your request.</p>
  <%-- INTENTIONAL info-exposure smell: dumps the exception straight to the page (2012-era habit). Not a bug. --%>
  <pre><%
     Object ex = request.getAttribute("javax.servlet.error.exception");
     if (exception != null) { out.print(exception.toString()); }
     else if (ex != null) { out.print(ex.toString()); }
     else { out.print("(no exception info)"); }
  %></pre>
  <p><a href="/">Back to home</a></p>
</body></html>
