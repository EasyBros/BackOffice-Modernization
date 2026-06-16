<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<html><head><title>404 Not Found - ShopMall</title><meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<style type="text/css">
  body { font-family:Verdana,sans-serif; font-size:13px; color:#444; text-align:center; padding-top:80px; background:#eef2f6; }
  .code { font-size:60px; color:#3b6ea5; font-weight:bold; }
  .msg { margin:10px 0 20px 0; }
  .uri { color:#999; font-size:11px; }
</style></head><body>
  <div class="code">404</div>
  <div class="msg">The page you requested was not found.</div>
  <div class="uri">Requested: <%= request.getAttribute("javax.servlet.error.request_uri") %></div>
  <p><a href="/">Back to home</a></p>
</body></html>
