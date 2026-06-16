<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html><head><title>ShopMall</title><meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<%@ include file="/WEB-INF/jsp/inc/head.jsp" %></head><body>
<div id="wrap">
  <%@ include file="/WEB-INF/jsp/inc/top.jsp" %>
  <div id="main">
    <%@ include file="/WEB-INF/jsp/inc/side.jsp" %>
    <div id="content">

      <div class="secttl">Product Detail</div>

      <div class="panel">
        <div style="float:left; width:200px;">
          <div class="thumb" style="height:120px; line-height:120px; text-align:center; border:1px solid #e3e9ef; border-radius:4px; color:#9fb2c4; font-weight:bold;
            background:-webkit-linear-gradient(top,#f7fafc,#e7eef4); background:linear-gradient(to bottom,#f7fafc,#e7eef4);">
            ${product.category}
          </div>
        </div>
        <div style="margin-left:220px;">
          <table class="form">
            <tr><td class="lbl">Name</td><td><b>${product.name}</b></td></tr>
            <tr><td class="lbl">Category</td><td>${product.category}</td></tr>
            <tr><td class="lbl">Seller</td><td>${product.sellerName}</td></tr>
            <tr><td class="lbl">Price</td><td class="pr" style="color:#d2461e; font-weight:bold; font-size:14px;">${product.price} <span class="won" style="font-size:11px; color:#888; font-weight:normal;">KRW</span></td></tr>
            <tr><td class="lbl">Status</td><td>${product.status}</td></tr>
          </table>
        </div>
        <div class="clear"></div>
      </div>

      <div class="secttl">Options</div>
      <div class="panel">
        <c:choose>
          <c:when test="${empty options}">
            <div class="empty">No options available.</div>
          </c:when>
          <c:otherwise>
            <table class="list">
              <tr>
                <th>Option</th>
                <th>Extra Price</th>
                <th>Stock</th>
                <th>Order</th>
              </tr>
              <c:forEach var="opt" items="${options}">
                <tr>
                  <td>${opt.optionName}</td>
                  <td>${opt.extraPrice} <span class="won" style="font-size:11px; color:#888;">KRW</span></td>
                  <td>${opt.stockQty}</td>
                  <td>
                    <c:choose>
                      <c:when test="${opt.stockQty > 0}">
                        <form action="/cart/add" method="post" style="display:inline;">
                          <input type="hidden" name="optionId" value="${opt.optionId}">
                          <input type="number" name="qty" value="1" min="1" style="width:42px;">
                          <input type="submit" class="btn-cart" value="Add to Cart">
                        </form>
                        <form action="/cart/add" method="post" style="display:inline;">
                          <input type="hidden" name="optionId" value="${opt.optionId}">
                          <input type="hidden" name="buyNow" value="1">
                          <input type="hidden" name="qty" value="1">
                          <input type="submit" class="btn-buy" value="Buy Now">
                        </form>
                      </c:when>
                      <c:otherwise>
                        <span style="color:#c62828; font-weight:bold;">Sold Out</span>
                      </c:otherwise>
                    </c:choose>
                  </td>
                </tr>
              </c:forEach>
            </table>
          </c:otherwise>
        </c:choose>
      </div>

      <div class="secttl">Reviews &amp; Ratings</div>
      <div class="panel">
        <div id="rating-summary"><div class="empty">Loading reviews...</div></div>
        <div id="review-list"></div>
        <div style="margin-top:14px; border-top:1px solid #eef2f6; padding-top:12px;">
          <c:choose>
            <c:when test="${not empty sessionScope.loginMember}">
              <div style="font-weight:bold; color:#2f5b8a; margin-bottom:6px;">Write a Review</div>
              <div>
                Rating:
                <select id="rv-rating">
                  <option value="5">5 - Great</option>
                  <option value="4">4 - Good</option>
                  <option value="3">3 - OK</option>
                  <option value="2">2 - Poor</option>
                  <option value="1">1 - Bad</option>
                </select>
              </div>
              <div style="margin-top:6px;"><input type="text" id="rv-title" placeholder="Title (optional)" style="width:60%;"></div>
              <div style="margin-top:6px;"><textarea id="rv-body" rows="3" style="width:100%;" placeholder="Your review"></textarea></div>
              <div style="margin-top:8px;">
                <button class="btn-buy" onclick="submitReview()">Submit Review</button>
                <span style="color:#888; font-size:11px;">&nbsp;Only verified purchasers can review.</span>
              </div>
              <div id="rv-msg" style="margin-top:8px;"></div>
            </c:when>
            <c:otherwise>
              <div class="empty"><a href="/login">Log in</a> to write a review (verified purchasers only).</div>
            </c:otherwise>
          </c:choose>
        </div>
      </div>

      <div class="secttl">Product Q&amp;A</div>
      <div class="panel">
        <div id="qna-list"><div class="empty">Loading Q&amp;A...</div></div>
        <div style="margin-top:14px; border-top:1px solid #eef2f6; padding-top:12px;">
          <c:choose>
            <c:when test="${not empty sessionScope.loginMember}">
              <div style="font-weight:bold; color:#2f5b8a; margin-bottom:6px;">Ask a Question</div>
              <div><textarea id="qna-q" rows="2" style="width:100%;" placeholder="Your question"></textarea></div>
              <div style="margin-top:8px;"><button class="btn-buy" onclick="submitQuestion()">Submit Question</button></div>
              <div id="qna-msg" style="margin-top:8px;"></div>
            </c:when>
            <c:otherwise>
              <div class="empty"><a href="/login">Log in</a> to ask a question.</div>
            </c:otherwise>
          </c:choose>
        </div>
      </div>

      <div><a href="/shop/products">&laquo; Back to Products</a></div>

    </div>
    <div class="clear"></div>
  </div>
  <%@ include file="/WEB-INF/jsp/inc/footer.jsp" %>
</div>
<script type="text/javascript">
  var RV_PRODUCT_ID = '${product.productId}';
  function loadReviews() {
    var xhr = new XMLHttpRequest();
    xhr.open('GET', '/api/products/' + RV_PRODUCT_ID + '/reviews', true);
    xhr.onreadystatechange = function() {
      if (xhr.readyState !== 4 || xhr.status !== 200) return;
      var data = JSON.parse(xhr.responseText);
      renderSummary(data.summary);
      renderList(data.reviews);
    };
    xhr.send();
  }
  function renderSummary(s) {
    var el = document.getElementById('rating-summary');
    if (!s || s.REVIEW_CNT == null) { el.innerHTML = '<div class="empty">No reviews yet.</div>'; return; }
    var avg = (s.AVG_RATING == null) ? 0 : Number(s.AVG_RATING);
    var html = '<b style="color:#d2461e; font-size:16px;">' + avg.toFixed(1) + ' / 5</b>'
             + ' &middot; ' + s.REVIEW_CNT + ' reviews &middot; <b>' + (s.SENTIMENT || '') + '</b><br>';
    var stars = [['5',s.STAR5],['4',s.STAR4],['3',s.STAR3],['2',s.STAR2],['1',s.STAR1]];
    for (var i = 0; i < stars.length; i++) {
      html += stars[i][0] + '★ : ' + (stars[i][1] || 0) + '<br>';
    }
    el.innerHTML = html;
  }
  function renderList(rows) {
    var el = document.getElementById('review-list');
    if (!rows || rows.length === 0) { el.innerHTML = ''; return; }
    var html = '<table class="list" style="margin-top:10px;"><tr><th>Rating</th><th>Title</th><th>Review</th><th>Verified</th></tr>';
    for (var i = 0; i < rows.length; i++) {
      var r = rows[i];
      html += '<tr><td>' + (r.RATING || '') + '★</td><td>' + (r.TITLE || '')
            + '</td><td>' + (r.BODY || '') + '</td><td>' + (r.VERIFIED_YN === 'Y' ? 'Yes' : 'No') + '</td></tr>';
    }
    html += '</table>';
    el.innerHTML = html;
  }
  function submitReview() {
    var body = {
      rating: parseInt(document.getElementById('rv-rating').value, 10),
      title: document.getElementById('rv-title').value,
      body: document.getElementById('rv-body').value
    };
    var xhr = new XMLHttpRequest();
    xhr.open('POST', '/api/products/' + RV_PRODUCT_ID + '/reviews', true);
    xhr.setRequestHeader('Content-Type', 'application/json');
    xhr.onreadystatechange = function() {
      if (xhr.readyState !== 4) return;
      var msg = document.getElementById('rv-msg');
      try {
        var res = JSON.parse(xhr.responseText);
        if (res.written) { msg.innerHTML = '<div class="msg ok">Review submitted.</div>'; loadReviews(); }
        else { msg.innerHTML = '<div class="msg err">' + (res.reason || 'failed') + '</div>'; }
      } catch (e) { msg.innerHTML = '<div class="msg err">request failed (HTTP ' + xhr.status + ')</div>'; }
    };
    xhr.send(JSON.stringify(body));
  }
  loadReviews();

  function loadQna() {
    var xhr = new XMLHttpRequest();
    xhr.open('GET', '/api/products/' + RV_PRODUCT_ID + '/qna', true);
    xhr.onreadystatechange = function() {
      if (xhr.readyState !== 4 || xhr.status !== 200) return;
      var rows = JSON.parse(xhr.responseText);
      var el = document.getElementById('qna-list');
      if (!rows || rows.length === 0) { el.innerHTML = '<div class="empty">No questions yet.</div>'; return; }
      var html = '<table class="list"><tr><th>Status</th><th>Question</th><th>Answer</th></tr>';
      for (var i = 0; i < rows.length; i++) {
        var r = rows[i];
        html += '<tr><td><b>' + (r.STATUS_LABEL || '') + '</b></td><td>' + (r.QUESTION || '')
              + '</td><td>' + (r.ANSWER_BODY || '-') + '</td></tr>';
      }
      html += '</table>';
      el.innerHTML = html;
    };
    xhr.send();
  }
  function submitQuestion() {
    var body = { question: document.getElementById('qna-q').value };
    var xhr = new XMLHttpRequest();
    xhr.open('POST', '/api/products/' + RV_PRODUCT_ID + '/qna', true);
    xhr.setRequestHeader('Content-Type', 'application/json');
    xhr.onreadystatechange = function() {
      if (xhr.readyState !== 4) return;
      var msg = document.getElementById('qna-msg');
      try {
        var res = JSON.parse(xhr.responseText);
        if (res.asked) { msg.innerHTML = '<div class="msg ok">Question submitted (PENDING).</div>'; loadQna(); }
        else { msg.innerHTML = '<div class="msg err">' + (res.reason || 'failed') + '</div>'; }
      } catch (e) { msg.innerHTML = '<div class="msg err">request failed (HTTP ' + xhr.status + ')</div>'; }
    };
    xhr.send(JSON.stringify(body));
  }
  loadQna();
</script>
</body></html>
