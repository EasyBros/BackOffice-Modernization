package com.shopmall.dao.impl;

import com.shopmall.dao.SellerDao;
import com.ibatis.sqlmap.client.SqlMapClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ibatis.support.SqlMapClientDaoSupport;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class SellerDaoImpl extends SqlMapClientDaoSupport implements SellerDao {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(SellerDaoImpl.class);

    @Autowired
    public void init(SqlMapClient sqlMapClient) {
        super.setSqlMapClient(sqlMapClient);
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> findAllSellers() {
        LOG.debug("Seller.findAllSellers");
        return getSqlMapClientTemplate().queryForList("Seller.findAllSellers");
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> findSellerById(long sellerId) {
        LOG.debug("Seller.findSellerById sellerId=" + sellerId);
        return (Map<String, Object>) getSqlMapClientTemplate().queryForObject("Seller.findSellerById", Long.valueOf(sellerId));
    }

    public int findCommissionByProductId(long productId) {
        LOG.debug("Seller.findCommissionByProductId productId=" + productId);
        Object v = getSqlMapClientTemplate().queryForObject("Seller.findCommissionByProductId", Long.valueOf(productId));
        return v == null ? 0 : ((Number) v).intValue();
    }
}
