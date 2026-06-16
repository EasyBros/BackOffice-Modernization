package com.shopmall.dao.impl;

import com.shopmall.dao.StockMovementDao;
import com.ibatis.sqlmap.client.SqlMapClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ibatis.support.SqlMapClientDaoSupport;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class StockMovementDaoImpl extends SqlMapClientDaoSupport implements StockMovementDao {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(StockMovementDaoImpl.class);

    @Autowired
    public void init(SqlMapClient sqlMapClient) {
        super.setSqlMapClient(sqlMapClient);
    }

    public void insertMovement(Map<String, Object> mv) {
        LOG.debug("Stock.insertMovement mv=" + mv);
        getSqlMapClientTemplate().insert("Stock.insertMovement", mv);   // selectKey -> movementId
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> findMovements() {
        LOG.debug("Stock.findMovements");
        return getSqlMapClientTemplate().queryForList("Stock.findMovements");
    }
}
