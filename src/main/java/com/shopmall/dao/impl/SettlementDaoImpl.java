package com.shopmall.dao.impl;

import com.shopmall.dao.SettlementDao;
import com.ibatis.sqlmap.client.SqlMapClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ibatis.support.SqlMapClientDaoSupport;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class SettlementDaoImpl extends SqlMapClientDaoSupport implements SettlementDao {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(SettlementDaoImpl.class);

    @Autowired
    public void init(SqlMapClient sqlMapClient) {
        super.setSqlMapClient(sqlMapClient);
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> grossBySeller(Map<String, Object> p) {
        LOG.debug("Settlement.grossBySeller p=" + p);
        return getSqlMapClientTemplate().queryForList("Settlement.grossBySeller", p);
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> commissionAuditCount(Map<String, Object> p) {
        LOG.debug("Settlement.commissionAuditCount p=" + p);
        return (Map<String, Object>) getSqlMapClientTemplate().queryForObject("Settlement.commissionAuditCount", p);
    }

    public void insertSettlement(Map<String, Object> header) {
        LOG.debug("Settlement.insertSettlement header=" + header);
        getSqlMapClientTemplate().insert("Settlement.insertSettlement", header);   // selectKey -> settlementId
    }

    public void insertSettlementLine(Map<String, Object> line) {
        LOG.debug("Settlement.insertSettlementLine line=" + line);
        getSqlMapClientTemplate().insert("Settlement.insertSettlementLine", line);
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> findSettlements() {
        LOG.debug("Settlement.findSettlements");
        return getSqlMapClientTemplate().queryForList("Settlement.findSettlements");
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> findSettlementById(long settlementId) {
        LOG.debug("Settlement.findSettlementById settlementId=" + settlementId);
        return (Map<String, Object>) getSqlMapClientTemplate().queryForObject("Settlement.findSettlementById", Long.valueOf(settlementId));
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> findSettlementLines(long settlementId) {
        LOG.debug("Settlement.findSettlementLines settlementId=" + settlementId);
        return getSqlMapClientTemplate().queryForList("Settlement.findSettlementLines", Long.valueOf(settlementId));
    }

    public void updateSettlementStatus(Map<String, Object> p) {
        LOG.debug("Settlement.updateSettlementStatus p=" + p);
        getSqlMapClientTemplate().update("Settlement.updateSettlementStatus", p);
    }
}
