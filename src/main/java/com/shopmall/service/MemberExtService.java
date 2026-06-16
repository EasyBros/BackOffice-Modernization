package com.shopmall.service;

import java.util.List;
import java.util.Map;

public interface MemberExtService {
    // address book
    Map<String, Object> addAddress(Map<String, Object> param);   // param: memberId, label, recipient, zipcode, address
    void removeAddress(long memberId, long addressId);
    List<Map<String, Object>> getAddresses(long memberId);
    // wishlist (getWishlist annotates each row with priceDropped/dropAmount via WishlistBiz)
    Map<String, Object> addWishlist(long memberId, long productId);
    void removeWishlist(long memberId, long wishlistId);
    List<Map<String, Object>> getWishlist(long memberId);
    // recently viewed
    void recordRecentView(long memberId, long productId);
    List<Map<String, Object>> getRecentViews(long memberId, int limit);
}
