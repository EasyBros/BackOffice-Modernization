package com.shopmall.dao.impl;

import com.shopmall.dao.OrderDao;
import com.ibatis.sqlmap.client.SqlMapClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ibatis.support.SqlMapClientDaoSupport;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
public class OrderDaoImpl extends SqlMapClientDaoSupport implements OrderDao {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(OrderDaoImpl.class);

    @Autowired
    public void init(SqlMapClient sqlMapClient) {
        super.setSqlMapClient(sqlMapClient);
    }

    // selectKey type="post" writes the generated order_id back into the map under "orderId"
    public void insertOrder(Map<String, Object> order) {
        getSqlMapClientTemplate().insert("Order.insertOrder", order);
    }

    public void insertOrderItem(Map<String, Object> item) {
        getSqlMapClientTemplate().insert("Order.insertOrderItem", item);
    }

    public void updateStatus(java.util.Map<String, Object> p) {
        LOG.debug("Order.updateStatus p=" + p);
        getSqlMapClientTemplate().update("Order.updateStatus", p);
    }

    @SuppressWarnings("unchecked")
    public java.util.List<java.util.Map<String, Object>> findOrdersByMember(long memberId) {
        LOG.debug("Order.findOrdersByMember memberId=" + memberId);
        return getSqlMapClientTemplate().queryForList("Order.findOrdersByMember", memberId);
    }

    @SuppressWarnings("unchecked")
    public java.util.List<java.util.Map<String, Object>> findOrdersByDateRange(java.util.Map<String, Object> p) {
        LOG.debug("Order.findOrdersByDateRange p=" + p);
        return getSqlMapClientTemplate().queryForList("Order.findOrdersByDateRange", p);
    }

    @SuppressWarnings("unchecked")
    public java.util.List<java.util.Map<String, Object>> findOrderItemsByOrderId(long orderId) {
        LOG.debug("Order.findOrderItemsByOrderId orderId=" + orderId);
        return getSqlMapClientTemplate().queryForList("Order.findOrderItemsByOrderId", orderId);
    }

    @SuppressWarnings("unchecked")
    public java.util.Map<String, Object> findOrderHeader(long orderId) {
        LOG.debug("Order.findOrderHeader orderId=" + orderId);
        return (java.util.Map<String, Object>) getSqlMapClientTemplate().queryForObject("Order.findOrderHeader", orderId);
    }

    public int countOrdersByMember(long memberId) {
        LOG.debug("Order.countOrdersByMember memberId=" + memberId);
        return ((Number) getSqlMapClientTemplate().queryForObject("Order.countOrdersByMember", memberId)).intValue();
    }

    @SuppressWarnings("unchecked")
    public java.util.List<java.util.Map<String, Object>> findRecentPaidOrders(java.util.Map<String, Object> p) {
        LOG.debug("Order.findRecentPaidOrders p=" + p);
        return getSqlMapClientTemplate().queryForList("Order.findRecentPaidOrders", p);
    }

    @SuppressWarnings("unchecked")
    public java.util.List<java.util.Map<String, Object>> salesDaily(java.util.Map<String, Object> p) {
        LOG.debug("Order.salesDaily p=" + p);
        return getSqlMapClientTemplate().queryForList("Order.salesDaily", p);
    }

    @SuppressWarnings("unchecked")
    public java.util.List<java.util.Map<String, Object>> salesByCategory(java.util.Map<String, Object> p) {
        LOG.debug("Order.salesByCategory p=" + p);
        return getSqlMapClientTemplate().queryForList("Order.salesByCategory", p);
    }

    @SuppressWarnings("unchecked")
    public java.util.List<java.util.Map<String, Object>> salesByGrade() {
        LOG.debug("Order.salesByGrade");
        return getSqlMapClientTemplate().queryForList("Order.salesByGrade");
    }

    @SuppressWarnings("unchecked")
    public java.util.List<java.util.Map<String, Object>> salesByPayMethod() {
        LOG.debug("Order.salesByPayMethod");
        return getSqlMapClientTemplate().queryForList("Order.salesByPayMethod");
    }

    @SuppressWarnings("unchecked")
    public java.util.List<java.util.Map<String, Object>> topSpenders(java.util.Map<String, Object> p) {
        LOG.debug("Order.topSpenders p=" + p);
        return getSqlMapClientTemplate().queryForList("Order.topSpenders", p);
    }

    @SuppressWarnings("unchecked")
    public java.util.List<java.util.Map<String, Object>> monthlyRevenue() {
        LOG.debug("Order.monthlyRevenue");
        return getSqlMapClientTemplate().queryForList("Order.monthlyRevenue");
    }

    public void insertAudit(java.util.Map<String, Object> a) {
        LOG.debug("Order.insertAudit a=" + a);
        getSqlMapClientTemplate().insert("Order.insertAudit", a);
    }

    public void insertNotification(java.util.Map<String, Object> n) {
        LOG.debug("Order.insertNotification n=" + n);
        getSqlMapClientTemplate().insert("Order.insertNotification", n);
    }

    public int countPaidPurchaseOfProduct(java.util.Map<String, Object> p) {
        LOG.debug("Order.countPaidPurchaseOfProduct p=" + p);
        return ((Number) getSqlMapClientTemplate().queryForObject("Order.countPaidPurchaseOfProduct", p)).intValue();
    }
}
