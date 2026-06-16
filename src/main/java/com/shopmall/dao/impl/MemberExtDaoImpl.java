package com.shopmall.dao.impl;

import com.shopmall.dao.MemberExtDao;
import com.ibatis.sqlmap.client.SqlMapClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ibatis.support.SqlMapClientDaoSupport;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class MemberExtDaoImpl extends SqlMapClientDaoSupport implements MemberExtDao {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(MemberExtDaoImpl.class);

    @Autowired
    public void init(SqlMapClient sqlMapClient) {
        super.setSqlMapClient(sqlMapClient);
    }

    // ----- address -----
    public void insertAddress(Map<String, Object> a) {
        LOG.debug("MemberExt.insertAddress a=" + a);
        getSqlMapClientTemplate().insert("MemberExt.insertAddress", a);
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> findAddressesByMember(long memberId) {
        LOG.debug("MemberExt.findAddressesByMember memberId=" + memberId);
        return getSqlMapClientTemplate().queryForList("MemberExt.findAddressesByMember", memberId);
    }

    public void deleteAddress(Map<String, Object> p) {
        LOG.debug("MemberExt.deleteAddress p=" + p);
        getSqlMapClientTemplate().delete("MemberExt.deleteAddress", p);
    }

    // ----- wishlist -----
    public void insertWishlist(Map<String, Object> w) {
        LOG.debug("MemberExt.insertWishlist w=" + w);
        getSqlMapClientTemplate().insert("MemberExt.insertWishlist", w);
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> findWishlistByMember(long memberId) {
        LOG.debug("MemberExt.findWishlistByMember memberId=" + memberId);
        return getSqlMapClientTemplate().queryForList("MemberExt.findWishlistByMember", memberId);
    }

    public void deleteWishlist(Map<String, Object> p) {
        LOG.debug("MemberExt.deleteWishlist p=" + p);
        getSqlMapClientTemplate().delete("MemberExt.deleteWishlist", p);
    }

    // ----- recently viewed -----
    public void insertRecentView(Map<String, Object> v) {
        LOG.debug("MemberExt.insertRecentView v=" + v);
        getSqlMapClientTemplate().insert("MemberExt.insertRecentView", v);
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> findRecentViewsByMember(Map<String, Object> p) {
        LOG.debug("MemberExt.findRecentViewsByMember p=" + p);
        return getSqlMapClientTemplate().queryForList("MemberExt.findRecentViewsByMember", p);
    }
}
