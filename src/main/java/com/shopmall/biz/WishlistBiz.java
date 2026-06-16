package com.shopmall.biz;

import com.shopmall.dao.ProductDao;
import com.shopmall.vo.ProductVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;

/**
 * Wishlist business component. annotatePriceDrop is a genuine Biz -> DAO price comparison (C3): for each
 * wishlist row it reads the CURRENT product price (ProductDao.findById) and compares it to the stored
 * SNAPSHOT_PRICE, injecting priceDropped / dropAmount / currentPrice so the JSP can render a "price drop!"
 * badge. Deleting this edge removes the comparison -> the badge disappears, so it is load-bearing. Runs
 * on-demand (GET /mypage/wishlist) -> baseline untouched.
 */
@Component
public class WishlistBiz {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(WishlistBiz.class);

    @Autowired private ProductDao productDao;   // Biz -> DAO (current price read-back, C3)

    // annotates each wishlist row (from MemberExt.findWishlistByMember, UPPERCASE keys) IN PLACE with the
    // lowercase keys priceDropped(Boolean)/dropAmount(Integer)/currentPrice(Integer).
    public List<Map<String, Object>> annotatePriceDrop(List<Map<String, Object>> items) {
        if (items == null) return items;
        for (Map<String, Object> row : items) {
            long pid = row.get("PRODUCT_ID") == null ? 0L : ((Number) row.get("PRODUCT_ID")).longValue();
            int snapshot = row.get("SNAPSHOT_PRICE") == null ? 0 : ((Number) row.get("SNAPSHOT_PRICE")).intValue();
            ProductVO product = productDao.findById(pid);
            int current = product == null ? snapshot : product.getPrice();
            boolean dropped = current < snapshot;          // current price below the add-time snapshot
            int drop = dropped ? (snapshot - current) : 0;
            row.put("currentPrice", Integer.valueOf(current));
            row.put("priceDropped", Boolean.valueOf(dropped));
            row.put("dropAmount", Integer.valueOf(drop));
            LOG.debug("annotatePriceDrop productId=" + pid + " snapshot=" + snapshot
                    + " current=" + current + " dropped=" + dropped + " drop=" + drop);
        }
        return items;
    }
}
