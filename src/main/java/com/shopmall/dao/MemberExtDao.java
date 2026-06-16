package com.shopmall.dao;

import java.util.List;
import java.util.Map;

public interface MemberExtDao {
    // address book
    void insertAddress(Map<String, Object> a);
    List<Map<String, Object>> findAddressesByMember(long memberId);
    void deleteAddress(Map<String, Object> p);             // param: addressId, memberId
    // wishlist (findWishlistByMember JOINs product -> SNAPSHOT_PRICE + current PRICE/NAME)
    void insertWishlist(Map<String, Object> w);
    List<Map<String, Object>> findWishlistByMember(long memberId);
    void deleteWishlist(Map<String, Object> p);            // param: wishlistId, memberId
    // recently viewed
    void insertRecentView(Map<String, Object> v);
    List<Map<String, Object>> findRecentViewsByMember(Map<String, Object> p);  // param: memberId, limit
}
