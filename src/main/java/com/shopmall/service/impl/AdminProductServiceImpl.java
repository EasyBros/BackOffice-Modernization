package com.shopmall.service.impl;

import com.shopmall.dao.ProductDao;
import com.shopmall.service.AdminProductService;
import com.shopmall.common.util.MoneyUtil;
import com.shopmall.common.util.ValidationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Admin product god-service. saveProduct is a deliberately overloaded god method (C1/C4): a SINGLE method
 * inlines create / update / sold-out branching plus per-option insert/update, gated only by what the form
 * map happens to contain. It runs in the AOP-advised REQUIRED tx (service.impl.*ServiceImpl) -- UNLIKE the
 * god AdminController, which calls DAOs directly OUTSIDE any tx (C4). setOptionStock / setProductStatus write
 * the SAME product_option.stock_qty row / product.status that InventoryBiz.reserveStock decrements & gates on
 * (shared mutable state, no lock -> last-writer-wins write/read contention, C3 -- load-bearing: a runtime
 * SOLD_OUT toggle really makes the next order skip deduction and zero its promo discount). ALL effects are
 * runtime-only on the in-memory H2 rows; the data.sql seed (products=14/16, option 21) is NEVER touched, so a
 * fresh container reboot restores the baseline.
 */
@Service
public class AdminProductServiceImpl implements AdminProductService {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(AdminProductServiceImpl.class);

    @Autowired private ProductDao productDao;

    @SuppressWarnings("unchecked")
    public Map<String, Object> saveProduct(Map<String, Object> form) {
        LOG.debug("saveProduct form=" + form);
        Map<String, Object> result = new HashMap<String, Object>();

        // ---- validate (name + price) ----
        String name = form.get("name") == null ? "" : String.valueOf(form.get("name"));
        if (ValidationUtil.isBlank(name)) {
            result.put("saved", Boolean.FALSE);
            result.put("reason", "product name required");
            return result;
        }
        int price = MoneyUtil.clampNonNegative(ValidationUtil.toInt(form.get("price")));
        String category = form.get("category") == null ? "" : String.valueOf(form.get("category"));
        String sellerName = form.get("sellerName") == null ? "" : String.valueOf(form.get("sellerName"));
        String mode = form.get("mode") == null ? "" : String.valueOf(form.get("mode"));
        long productId = ValidationUtil.toLong(form.get("productId"));   // 0 when absent -> CREATE

        // status policy inlined here (god): explicit mode==SOLD_OUT wins, else ON_SALE.
        String status = "SOLD_OUT".equals(mode) ? "SOLD_OUT" : "ON_SALE";

        Map<String, Object> row = new HashMap<String, Object>();
        row.put("name", name);
        row.put("category", category);
        row.put("price", Integer.valueOf(price));
        row.put("sellerName", sellerName);
        row.put("status", status);

        if (productId == 0L) {
            // ---- CREATE branch ----
            productDao.insertProduct(row);                 // selectKey -> row["productId"]
            productId = ValidationUtil.toLong(row.get("productId"));
            result.put("mode", "CREATE");
            LOG.info("saveProduct CREATE productId=" + productId + " name=" + name);
        } else {
            // ---- UPDATE branch ----
            row.put("productId", Long.valueOf(productId));
            productDao.updateProduct(row);
            if ("SOLD_OUT".equals(mode)) {
                // god: SOLD_OUT toggle inlined into the same method (flips shared product.status, C3)
                Map<String, Object> sp = new HashMap<String, Object>();
                sp.put("productId", Long.valueOf(productId));
                sp.put("status", "SOLD_OUT");
                productDao.setProductStatus(sp);
            }
            result.put("mode", "UPDATE");
            LOG.info("saveProduct UPDATE productId=" + productId + " mode=" + mode);
        }

        // ---- options (optional list; optionId present -> update, absent -> insert) ----
        Object optsObj = form.get("options");
        if (optsObj instanceof List) {
            List<Map<String, Object>> options = (List<Map<String, Object>>) optsObj;
            for (Map<String, Object> opt : options) {
                String optName = opt.get("optionName") == null ? "" : String.valueOf(opt.get("optionName"));
                if (ValidationUtil.isBlank(optName)) continue;   // skip blank option rows
                long optionId = ValidationUtil.toLong(opt.get("optionId"));
                int extraPrice = MoneyUtil.clampNonNegative(ValidationUtil.toInt(opt.get("extraPrice")));
                int stockQty = MoneyUtil.clampNonNegative(ValidationUtil.toInt(opt.get("stockQty")));
                if (optionId == 0L) {
                    Map<String, Object> o = new HashMap<String, Object>();
                    o.put("productId", Long.valueOf(productId));
                    o.put("optionName", optName);
                    o.put("extraPrice", Integer.valueOf(extraPrice));
                    o.put("stockQty", Integer.valueOf(stockQty));
                    productDao.insertProductOption(o);   // selectKey -> o["optionId"]
                } else {
                    Map<String, Object> o = new HashMap<String, Object>();
                    o.put("optionId", Long.valueOf(optionId));
                    o.put("optionName", optName);
                    o.put("extraPrice", Integer.valueOf(extraPrice));
                    productDao.updateProductOption(o);
                    // stock edits share the deductStock row (C3)
                    Map<String, Object> so = new HashMap<String, Object>();
                    so.put("optionId", Long.valueOf(optionId));
                    so.put("stockQty", Integer.valueOf(stockQty));
                    productDao.setOptionStock(so);
                }
            }
        }

        result.put("saved", Boolean.TRUE);
        result.put("productId", Long.valueOf(productId));
        return result;
    }

    public Map<String, Object> setProductStatus(long productId, String status) {
        Map<String, Object> p = new HashMap<String, Object>();
        p.put("productId", Long.valueOf(productId));
        p.put("status", status);
        productDao.setProductStatus(p);   // shared product.status (C3)
        LOG.info("setProductStatus productId=" + productId + " status=" + status);
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("productId", Long.valueOf(productId));
        result.put("status", status);
        result.put("saved", Boolean.TRUE);
        return result;
    }

    public Map<String, Object> setOptionStock(long optionId, int stockQty) {
        Map<String, Object> o = new HashMap<String, Object>();
        o.put("optionId", Long.valueOf(optionId));
        o.put("stockQty", Integer.valueOf(MoneyUtil.clampNonNegative(stockQty)));
        productDao.setOptionStock(o);   // SAME row as InventoryBiz.reserveStock/deductStock (C3)
        LOG.info("setOptionStock optionId=" + optionId + " stockQty=" + stockQty);
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("optionId", Long.valueOf(optionId));
        result.put("stockQty", Integer.valueOf(MoneyUtil.clampNonNegative(stockQty)));
        result.put("saved", Boolean.TRUE);
        return result;
    }
}
