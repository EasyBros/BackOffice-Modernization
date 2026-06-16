<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"
         import="java.util.*, com.shopmall.vo.ProductVO, com.shopmall.vo.ProductOptionVO" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html><head><title>ShopMall Admin - Product Form</title><meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
<%@ include file="/WEB-INF/jsp/inc/admin-head.jsp" %></head><body>
<div id="adm-wrap">
  <%@ include file="/WEB-INF/jsp/inc/admin-nav.jsp" %>
  <div id="adm-main">
    <%
      ProductVO product = (ProductVO) request.getAttribute("product");
      List options = (List) request.getAttribute("options");
      boolean editing = product != null;
    %>
    <div class="secttl"><%= editing ? "Edit Product #" + product.getProductId() : "New Product" %></div>
    <div class="panel">
      <form action="/admin/products/save" method="post">
        <% if (editing) { %><input type="hidden" name="productId" value="<%= product.getProductId() %>"><% } %>
        <table class="form">
          <tr><td class="lbl">Name</td><td><input type="text" name="name" value="<%= editing ? product.getName() : "" %>" style="width:300px;"></td></tr>
          <tr><td class="lbl">Category</td><td><input type="text" name="category" value="<%= editing ? product.getCategory() : "" %>" style="width:160px;"> (e.g. ELECTRONICS)</td></tr>
          <tr><td class="lbl">Price</td><td><input type="text" name="price" value="<%= editing ? String.valueOf(product.getPrice()) : "0" %>" style="width:120px;"></td></tr>
          <tr><td class="lbl">Seller</td><td><input type="text" name="sellerName" value="<%= editing ? (product.getSellerName()==null?"":product.getSellerName()) : "" %>" style="width:200px;"></td></tr>
          <tr><td class="lbl">Mode</td><td>
            <select name="mode">
              <option value="">ON_SALE</option>
              <option value="SOLD_OUT">SOLD_OUT</option>
            </select>
          </td></tr>
        </table>

        <div class="secttl" style="margin-top:14px;">Options &amp; Stock</div>
        <table class="list">
          <tr><th>Option Id</th><th>Option Name</th><th>Extra Price</th><th>Stock Qty</th></tr>
          <%
            if (options != null) for (Object oo : options) {
              ProductOptionVO opt = (ProductOptionVO) oo;
          %>
            <tr>
              <td><input type="hidden" name="optionId" value="<%= opt.getOptionId() %>"><%= opt.getOptionId() %></td>
              <td><input type="text" name="optionName" value="<%= opt.getOptionName() %>"></td>
              <td><input type="text" name="extraPrice" value="<%= opt.getExtraPrice() %>" style="width:80px;"></td>
              <td><input type="text" name="stockQty" value="<%= opt.getStockQty() %>" style="width:80px;"></td>
            </tr>
          <% } %>
          <tr>
            <td><input type="hidden" name="optionId" value=""><i>(new)</i></td>
            <td><input type="text" name="optionName" value="" placeholder="new option"></td>
            <td><input type="text" name="extraPrice" value="0" style="width:80px;"></td>
            <td><input type="text" name="stockQty" value="0" style="width:80px;"></td>
          </tr>
        </table>

        <div style="margin-top:12px;"><button type="submit" class="btn-buy">Save</button>
          &nbsp;<a class="btn-cart" href="/admin/products">Cancel</a></div>
      </form>
    </div>
  </div>
  <div id="adm-footer">ShopMall Admin &middot; internal use only</div>
</div>
</body></html>
