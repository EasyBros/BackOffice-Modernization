<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
<title>ShopMall - Your Everyday Online Store</title>
<meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<%@ include file="/WEB-INF/jsp/inc/head.jsp" %>
<style type="text/css">
  #hero { border:1px solid #c5d0db; border-radius:6px; padding:16px 18px; margin-bottom:14px;
    background:-webkit-linear-gradient(top,#ffffff,#eef4fa); background:linear-gradient(to bottom,#ffffff,#eef4fa);
    -webkit-box-shadow:0 1px 3px rgba(0,0,0,0.15); box-shadow:0 1px 3px rgba(0,0,0,0.15); }
  #hero h2 { margin:0 0 6px 0; color:#2f5b8a; font-size:18px; }
  #hero p { margin:4px 0; line-height:1.6; color:#444; }
  #hero .badge { display:inline-block; background:#ff7a18; color:#fff; font-weight:bold; padding:2px 8px; border-radius:3px; font-size:11px; margin-right:6px; }
  #stack { width:230px; float:right; margin:0 0 14px 14px; }
  #stack .box { border:1px solid #c5d0db; border-radius:6px; overflow:hidden; -webkit-box-shadow:0 1px 3px rgba(0,0,0,0.15); box-shadow:0 1px 3px rgba(0,0,0,0.15); }
  #stack .box .ttl { background:-webkit-linear-gradient(top,#6b7f93,#455a6e); background:linear-gradient(to bottom,#6b7f93,#455a6e); color:#fff; font-weight:bold; padding:7px 10px; font-size:12px; }
  #stack table { width:100%; border-collapse:collapse; background:#fff; }
  #stack td { padding:5px 9px; border-bottom:1px solid #eef2f6; font-size:11px; }
  #stack td.k { color:#777; width:78px; }
  #stack td.v { color:#234; font-weight:bold; }
  /* intro banner sits in the middle column, clear of the floated tech-stack box (230px + 14px gap) */
  #hero { margin-right:244px; }
  /* the product grid clears the tech-stack box and uses the full width to the right edge,
     so Best Items line up under that boundary and the cards are larger / more prominent */
  #goods { clear:right; margin-left:166px; }
  #goods .secttl { margin-top:0; }
  #goods .card { width:210px; min-height:200px; }
  #goods .card .thumb { height:120px; line-height:120px; }
</style>
</head>
<body>
<div id="wrap">

  <%@ include file="/WEB-INF/jsp/inc/top.jsp" %>

  <div id="main">

    <div id="stack">
      <div class="box">
        <div class="ttl">System / Tech Stack</div>
        <table>
          <tr><td class="k">Language</td><td class="v">Java 8</td></tr>
          <tr><td class="k">Framework</td><td class="v">Spring 3.2 (XML)</td></tr>
          <tr><td class="k">Data</td><td class="v">iBATIS 2.3</td></tr>
          <tr><td class="k">View</td><td class="v">JSP + JSTL</td></tr>
          <tr><td class="k">WAS</td><td class="v">Tomcat 7 (WAR)</td></tr>
          <tr><td class="k">DB</td><td class="v">PostgreSQL (H2 in-memory)</td></tr>
          <tr><td class="k">Build</td><td class="v">Maven</td></tr>
        </table>
      </div>
    </div>

    <div id="hero">
      <h2>ShopMall &mdash; Legacy Modernization Sample</h2>
      <p>
        <span class="badge">LEGACY</span>
        A deliberately old-style online shopping mall, built the way Java web apps were made
        in the early 2010s. It runs end-to-end (catalog browsing &amp; order placement) on an
        embedded in-memory database &mdash; no external setup required.
      </p>
      <p>
        This application is the <b>starting point for a hands-on modernization exercise</b>:
        upgrading the JDK, moving from XML Spring to Spring Boot, untangling the order service,
        and replacing JSP with a REST/SPA front end &mdash; all driven by an AI coding agent.
      </p>
    </div>

    <%@ include file="/WEB-INF/jsp/inc/side.jsp" %>

    <div id="goods">
      <div class="secttl">Best Items &nbsp;(<c:out value="${productCount}"/> products on sale)</div>
      <c:forEach var="p" items="${products}">
        <div class="card">
          <div class="thumb"><a href="/shop/product?id=${p.productId}">${p.category}</a></div>
          <div class="nm"><a href="/shop/product?id=${p.productId}">${p.name}</a></div>
          <div class="pr">${p.price}<span class="won"> KRW</span>
            <a href="/shop/product?id=${p.productId}"><input type="button" class="buy" value="BUY"></a>
          </div>
          <div class="by">by ${p.sellerName}</div>
        </div>
      </c:forEach>
      <div class="clear"></div>
    </div>

    <div class="clear"></div>
  </div>

  <%@ include file="/WEB-INF/jsp/inc/footer.jsp" %>

</div>
</body>
</html>
