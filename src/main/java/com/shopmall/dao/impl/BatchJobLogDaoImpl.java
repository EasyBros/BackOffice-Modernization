package com.shopmall.dao.impl;

import com.shopmall.dao.BatchJobLogDao;
import com.ibatis.sqlmap.client.SqlMapClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ibatis.support.SqlMapClientDaoSupport;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class BatchJobLogDaoImpl extends SqlMapClientDaoSupport implements BatchJobLogDao {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(BatchJobLogDaoImpl.class);

    @Autowired
    public void init(SqlMapClient sqlMapClient) {
        super.setSqlMapClient(sqlMapClient);
    }

    public void insertJobLog(Map<String, Object> log) {
        LOG.debug("Batch.insertJobLog log=" + log);
        getSqlMapClientTemplate().insert("Batch.insertJobLog", log);   // selectKey -> jobLogId
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> findJobLogs() {
        LOG.debug("Batch.findJobLogs");
        return getSqlMapClientTemplate().queryForList("Batch.findJobLogs");
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> findJobLogsByName(Map<String, Object> p) {
        LOG.debug("Batch.findJobLogsByName p=" + p);
        return getSqlMapClientTemplate().queryForList("Batch.findJobLogsByName", p);
    }
}
