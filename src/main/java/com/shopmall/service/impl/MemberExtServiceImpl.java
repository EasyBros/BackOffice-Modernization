package com.shopmall.service.impl;

import com.shopmall.biz.WishlistBiz;
import com.shopmall.dao.MemberExtDao;
import com.shopmall.dao.ProductDao;
import com.shopmall.service.MemberExtService;
import com.shopmall.vo.ProductVO;
import com.shopmall.common.util.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Member-extension service (address book / wishlist / recently viewed). addWishlist snapshots the CURRENT
 * product price (ProductDao.findById) so getWishlist can flag a price drop via WishlistBiz (Biz->DAO, C3).
 * Address book is a saved-address convenience -> NEVER consumed by the 4 baseline order calls (placeOrder
 * still takes explicit zipcode/address). All effects on-demand -> baseline untouched.
 * service.impl.*ServiceImpl -> REQUIRED tx (get* read-only).
 */
@Service
public class MemberExtServiceImpl implements MemberExtService {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(MemberExtServiceImpl.class);

    @Autowired private MemberExtDao memberExtDao;
    @Autowired private ProductDao productDao;       // price snapshot at add time
    @Autowired private WishlistBiz wishlistBiz;     // price-drop annotation (Biz->DAO, C3)

    // ----- address book -----
    public Map<String, Object> addAddress(Map<String, Object> param) {
        Map<String, Object> row = new HashMap<String, Object>();
        row.put("memberId", param.get("memberId"));
        row.put("label", param.get("label"));
        row.put("recipient", param.get("recipient"));
        row.put("zipcode", param.get("zipcode"));
        row.put("address", param.get("address"));
        row.put("isDefault", "N");
        row.put("createdAt", DateUtil.today());
        memberExtDao.insertAddress(row);
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("addressId", row.get("addressId"));
        result.put("saved", Boolean.TRUE);
        LOG.info("addAddress memberId=" + param.get("memberId") + " addressId=" + row.get("addressId"));
        return result;
    }

    public void removeAddress(long memberId, long addressId) {
        Map<String, Object> p = new HashMap<String, Object>();
        p.put("memberId", Long.valueOf(memberId));
        p.put("addressId", Long.valueOf(addressId));
        memberExtDao.deleteAddress(p);
    }

    public List<Map<String, Object>> getAddresses(long memberId) {
        return memberExtDao.findAddressesByMember(memberId);
    }

    // ----- wishlist -----
    public Map<String, Object> addWishlist(long memberId, long productId) {
        ProductVO product = productDao.findById(productId);
        int snapshot = product == null ? 0 : product.getPrice();   // snapshot the CURRENT price
        Map<String, Object> row = new HashMap<String, Object>();
        row.put("memberId", Long.valueOf(memberId));
        row.put("productId", Long.valueOf(productId));
        row.put("snapshotPrice", Integer.valueOf(snapshot));
        row.put("createdAt", DateUtil.today());
        memberExtDao.insertWishlist(row);
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("wishlistId", row.get("wishlistId"));
        result.put("snapshotPrice", Integer.valueOf(snapshot));
        result.put("saved", Boolean.TRUE);
        LOG.info("addWishlist memberId=" + memberId + " productId=" + productId + " snapshot=" + snapshot);
        return result;
    }

    public void removeWishlist(long memberId, long wishlistId) {
        Map<String, Object> p = new HashMap<String, Object>();
        p.put("memberId", Long.valueOf(memberId));
        p.put("wishlistId", Long.valueOf(wishlistId));
        memberExtDao.deleteWishlist(p);
    }

    public List<Map<String, Object>> getWishlist(long memberId) {
        List<Map<String, Object>> items = memberExtDao.findWishlistByMember(memberId);
        // C3: WishlistBiz reads the current price (ProductDao) and injects priceDropped/dropAmount/currentPrice.
        return wishlistBiz.annotatePriceDrop(items);
    }

    // ----- recently viewed -----
    public void recordRecentView(long memberId, long productId) {
        Map<String, Object> row = new HashMap<String, Object>();
        row.put("memberId", Long.valueOf(memberId));
        row.put("productId", Long.valueOf(productId));
        row.put("viewedAt", DateUtil.today());
        memberExtDao.insertRecentView(row);
    }

    public List<Map<String, Object>> getRecentViews(long memberId, int limit) {
        Map<String, Object> p = new HashMap<String, Object>();
        p.put("memberId", Long.valueOf(memberId));
        p.put("limit", Integer.valueOf(limit));
        return memberExtDao.findRecentViewsByMember(p);
    }
}
