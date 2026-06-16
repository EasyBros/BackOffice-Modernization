package com.shopmall.dao.impl;

import com.shopmall.dao.ProductDao;
import com.shopmall.vo.ProductVO;
import com.shopmall.vo.ProductOptionVO;
import com.ibatis.sqlmap.client.SqlMapClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ibatis.support.SqlMapClientDaoSupport;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class ProductDaoImpl extends SqlMapClientDaoSupport implements ProductDao {

    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(ProductDaoImpl.class);

    @Autowired
    public void init(SqlMapClient sqlMapClient) {
        super.setSqlMapClient(sqlMapClient);
    }

    @SuppressWarnings("unchecked")
    public List<ProductVO> findAllOnSale() {
        return getSqlMapClientTemplate().queryForList("Product.findAllOnSale");
    }

    @SuppressWarnings("unchecked")
    public List<ProductVO> search(Map<String, Object> param) {
        return getSqlMapClientTemplate().queryForList("Product.search", param);
    }

    public ProductVO findById(long id) {
        return (ProductVO) getSqlMapClientTemplate().queryForObject("Product.findById", id);
    }

    @SuppressWarnings("unchecked")
    public List<ProductOptionVO> findOptionsByProductId(long productId) {
        return getSqlMapClientTemplate().queryForList("Product.findOptionsByProductId", productId);
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> findOptionById(long optionId) {
        return (Map<String, Object>) getSqlMapClientTemplate().queryForObject("Product.findOptionById", optionId);
    }

    public void deductStock(Map<String, Object> param) {
        getSqlMapClientTemplate().update("Product.deductStock", param);
    }

    public void restock(Map<String, Object> param) {
        getSqlMapClientTemplate().update("Product.restock", param);
    }

    @SuppressWarnings("unchecked")
    public java.util.Map<String, Object> findShippingQuote(java.util.Map<String, Object> p) {
        LOG.debug("Product.findShippingQuote p={}", p);
        return (java.util.Map<String, Object>) getSqlMapClientTemplate().queryForObject("Product.findShippingQuote", p);
    }

    @SuppressWarnings("unchecked")
    public java.util.List<java.util.Map<String, Object>> findLowStockOptions(java.util.Map<String, Object> p) {
        LOG.debug("Product.findLowStockOptions p={}", p);
        return getSqlMapClientTemplate().queryForList("Product.findLowStockOptions", p);
    }

    @SuppressWarnings("unchecked")
    public List<ProductVO> findProductsPaged(java.util.Map<String, Object> p) {
        LOG.debug("Product.findProductsPaged p={}", p);
        return getSqlMapClientTemplate().queryForList("Product.findProductsPaged", p);
    }

    @SuppressWarnings("unchecked")
    public java.util.List<java.util.Map<String, Object>> findCategorySummary(java.util.Map<String, Object> p) {
        LOG.debug("Product.findCategorySummary p={}", p);
        return getSqlMapClientTemplate().queryForList("Product.findCategorySummary", p);
    }

    @SuppressWarnings("unchecked")
    public java.util.List<java.util.Map<String, Object>> findTopSellers(java.util.Map<String, Object> p) {
        LOG.debug("Product.findTopSellers p={}", p);
        return getSqlMapClientTemplate().queryForList("Product.findTopSellers", p);
    }

    @SuppressWarnings("unchecked")
    public java.util.List<java.util.Map<String, Object>> findPriceBand() {
        LOG.debug("Product.findPriceBand");
        return getSqlMapClientTemplate().queryForList("Product.findPriceBand");
    }

    public int countOnSale() {
        LOG.debug("Product.countOnSale");
        return ((Number) getSqlMapClientTemplate().queryForObject("Product.countOnSale")).intValue();
    }

    // ----- Phase 3 admin write paths (runtime-only) -----
    public void insertProduct(Map<String, Object> p) {
        LOG.debug("Product.insertProduct p={}", p);
        getSqlMapClientTemplate().insert("Product.insertProduct", p);   // selectKey -> p["productId"]
    }

    public void updateProduct(Map<String, Object> p) {
        LOG.debug("Product.updateProduct p={}", p);
        getSqlMapClientTemplate().update("Product.updateProduct", p);
    }

    public void setProductStatus(Map<String, Object> p) {
        LOG.debug("Product.setProductStatus p={}", p);
        getSqlMapClientTemplate().update("Product.setProductStatus", p);
    }

    public void insertProductOption(Map<String, Object> o) {
        LOG.debug("Product.insertProductOption o={}", o);
        getSqlMapClientTemplate().insert("Product.insertProductOption", o);   // selectKey -> o["optionId"]
    }

    public void updateProductOption(Map<String, Object> o) {
        LOG.debug("Product.updateProductOption o={}", o);
        getSqlMapClientTemplate().update("Product.updateProductOption", o);
    }

    public void setOptionStock(Map<String, Object> o) {
        LOG.debug("Product.setOptionStock o={}", o);
        getSqlMapClientTemplate().update("Product.setOptionStock", o);   // SAME row as deductStock (C3)
    }
}
