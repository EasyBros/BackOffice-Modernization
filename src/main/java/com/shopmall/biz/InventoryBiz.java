package com.shopmall.biz;

import com.shopmall.dao.ProductDao;
import com.shopmall.service.ProductService;
import com.shopmall.vo.ProductVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class InventoryBiz {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(InventoryBiz.class);

    @Autowired private ProductDao productDao;
    @Autowired private ProductService productService;   // Biz -> Service (back-edge)
    @Autowired private OrderBiz orderBiz;                // mutual cycle with OrderBiz
    @Autowired private ReturnBiz returnBiz;              // REVERSE mutual cycle with ReturnBiz (RMA)

    // relocated stock-deduction loop (was inline in OrderServiceImpl)
    @SuppressWarnings("unchecked")
    public void reserveStock(Map<String,Object> ctx) {
        List<Map<String,Object>> lineItems = (List<Map<String,Object>>) ctx.get("lineItems");
        if (lineItems == null) return;
        for (Map<String,Object> li : lineItems) {
            // Biz -> Service -> DAO read-back GATES the write: we deduct stock ONLY if the product the
            // option belongs to is still ON_SALE. The read result is consequential, not discarded.
            // For baseline (all ordered options resolve to ON_SALE products) the deduction happens exactly
            // as before; a non-ON_SALE product is recorded as a stock-hold and its deduction is SKIPPED.
            long pid = ((Number) li.get("productId")).longValue();
            ProductVO product = productService.getProduct(pid);
            boolean onSale = product != null && "ON_SALE".equals(product.getStatus());
            if (!onSale) {
                List<Map<String,Object>> warnings = (List<Map<String,Object>>) ctx.get("stockHoldWarning");
                if (warnings == null) {
                    warnings = new ArrayList<Map<String,Object>>();
                    ctx.put("stockHoldWarning", warnings);
                }
                Map<String,Object> w = new java.util.HashMap<String,Object>();
                w.put("productId", Long.valueOf(pid));
                w.put("status", product == null ? "UNKNOWN" : product.getStatus());
                warnings.add(w);
                LOG.warn("stock hold: skipping deduction for product " + pid
                        + " status=" + (product == null ? "UNKNOWN" : product.getStatus()));
                continue;   // skip the deduction for non-sellable products
            }
            Map<String,Object> sp = new java.util.HashMap<String,Object>();
            sp.put("optionId", li.get("optionId"));
            sp.put("qty", li.get("qty"));
            productDao.deductStock(sp);
        }
    }

    // cycle target: called unconditionally by OrderBiz.applyCoupon; the ONLY route by which the final
    // order discount is produced (via the recomputeAfterHold call-back). Deleting this back-edge leaves
    // ctx "discount" unset and OrderBiz.applyCoupon throws -> the order cannot be charged.
    //
    // Before handing control back to OrderBiz to COMPUTE the discount, InventoryBiz contributes the one
    // input only it can know: whether the order is in a promo-eligible inventory state. recomputeAfterHold
    // uses this to decide whether a coupon discount is honored at all. The flag is written into ctx and is
    // genuinely consequential — an order whose line items are not all on-sale gets its discount zeroed.
    public void flagPromoHold(Map<String,Object> ctx) {
        boolean promoEligible = promoStockEligible(ctx);
        ctx.put("promoStockEligible", Boolean.valueOf(promoEligible));
        LOG.debug("promo hold flagged for order ctx, promoStockEligible=" + promoEligible);
        orderBiz.recomputeAfterHold(ctx);   // OrderBiz <-> InventoryBiz bidirectional
    }

    // Promo eligibility gate the rest of the order math cannot evaluate on its own: a coupon promotion is
    // only valid while every ordered line item is in a sellable (ON_SALE) state. Resolved here via the
    // Biz -> Service read-back, so this is knowledge unique to the inventory side of the cycle. Genuinely
    // can be false (the catalog contains SOLD_OUT products); for baseline orders all line items resolve to
    // ON_SALE products, so it is true and the coupon discount is honored unchanged.
    @SuppressWarnings("unchecked")
    public boolean promoStockEligible(Map<String,Object> ctx) {
        List<Map<String,Object>> lineItems = (List<Map<String,Object>>) ctx.get("lineItems");
        if (lineItems == null || lineItems.isEmpty()) return false;
        for (Map<String,Object> li : lineItems) {
            long pid = ((Number) li.get("productId")).longValue();
            ProductVO product = productService.getProduct(pid);
            if (product == null || !"ON_SALE".equals(product.getStatus())) {
                LOG.warn("promo not eligible: product " + pid + " status="
                        + (product == null ? "UNKNOWN" : product.getStatus()));
                return false;
            }
        }
        return true;
    }

    // REVERSE-CYCLE entry from ReturnBiz.processReturn. Mirror of flagPromoHold on the return side: the
    // inventory side contributes the ONE input only it can know (whether each returned option's product is
    // still ON_SALE) and writes a per-line restockEligible flag into ctx, then hands control BACK to
    // ReturnBiz.recomputeRefundAfterRestock (the sole writer of the FINAL restock decision + refundAmount).
    // Deleting this edge leaves ctx "restockEligible" unset -> recomputeRefundAfterRestock throws -> no refund.
    @SuppressWarnings("unchecked")
    public void confirmRestockEligible(Map<String,Object> ctx) {
        List<Map<String,Object>> lineItems = (List<Map<String,Object>>) ctx.get("lineItems");
        boolean allEligible = true;
        if (lineItems == null || lineItems.isEmpty()) {
            allEligible = false;
        } else {
            for (Map<String,Object> li : lineItems) {
                long pid = ((Number) li.get("productId")).longValue();
                ProductVO product = productService.getProduct(pid);
                boolean onSale = product != null && "ON_SALE".equals(product.getStatus());
                if (!onSale) {
                    // a SOLD_OUT product's stock is NOT re-added (legacy policy: discontinued SKUs are not
                    // returned to sellable inventory). Genuinely can be false: data.sql seeds SOLD_OUT products.
                    LOG.warn("restock hold: product " + pid + " not ON_SALE status="
                            + (product == null ? "UNKNOWN" : product.getStatus()));
                    allEligible = false;
                }
            }
        }
        ctx.put("restockEligible", Boolean.valueOf(allEligible));
        LOG.debug("confirmRestockEligible restockEligible=" + allEligible);
        returnBiz.recomputeRefundAfterRestock(ctx);   // ReturnBiz <-> InventoryBiz reverse cycle callback
    }

    // Mirror of reserveStock. Re-adds the deducted stock for each returned line item. Gated by the
    // per-line ON_SALE check (same gate reserveStock uses for deduction): a non-sellable product is skipped.
    // For the new RMA regression (alice returns option 1, an ON_SALE product) every line is restocked.
    @SuppressWarnings("unchecked")
    public void restock(Map<String,Object> ctx) {
        List<Map<String,Object>> lineItems = (List<Map<String,Object>>) ctx.get("lineItems");
        if (lineItems == null) return;
        for (Map<String,Object> li : lineItems) {
            long pid = ((Number) li.get("productId")).longValue();
            ProductVO product = productService.getProduct(pid);
            boolean onSale = product != null && "ON_SALE".equals(product.getStatus());
            if (!onSale) {
                LOG.warn("restock skip: product " + pid + " not ON_SALE status="
                        + (product == null ? "UNKNOWN" : product.getStatus()));
                continue;   // skip re-adding stock for non-sellable products
            }
            Map<String,Object> sp = new java.util.HashMap<String,Object>();
            sp.put("optionId", li.get("optionId"));
            sp.put("qty", li.get("qty"));
            productDao.restock(sp);
        }
    }
}
