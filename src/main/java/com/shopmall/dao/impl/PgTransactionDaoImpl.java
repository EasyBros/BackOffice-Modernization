package com.shopmall.dao.impl;

import com.shopmall.dao.PgTransactionDao;
import com.ibatis.sqlmap.client.SqlMapClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ibatis.support.SqlMapClientDaoSupport;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class PgTransactionDaoImpl extends SqlMapClientDaoSupport implements PgTransactionDao {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(PgTransactionDaoImpl.class);

    @Autowired
    public void init(SqlMapClient sqlMapClient) {
        super.setSqlMapClient(sqlMapClient);
    }

    public void insertPgTx(Map<String, Object> tx) {
        LOG.debug("PgTx.insertPgTx tx=" + tx);
        getSqlMapClientTemplate().insert("PgTx.insertPgTx", tx);   // selectKey -> pgTxId
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> reconcileMismatches(Map<String, Object> p) {
        LOG.debug("PgTx.reconcileMismatches p=" + p);
        return getSqlMapClientTemplate().queryForList("PgTx.reconcileMismatches", p);
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> findPgTx() {
        LOG.debug("PgTx.findPgTx");
        return getSqlMapClientTemplate().queryForList("PgTx.findPgTx");
    }
}
