package com.shopmall.dao.impl;

import com.shopmall.dao.NotificationLogDao;
import com.ibatis.sqlmap.client.SqlMapClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ibatis.support.SqlMapClientDaoSupport;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class NotificationLogDaoImpl extends SqlMapClientDaoSupport implements NotificationLogDao {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(NotificationLogDaoImpl.class);

    @Autowired
    public void init(SqlMapClient sqlMapClient) {
        super.setSqlMapClient(sqlMapClient);
    }

    public void insertLog(Map<String, Object> log) {
        LOG.debug("Notification.insertLog log=" + log);
        getSqlMapClientTemplate().insert("Notification.insertLog", log);   // selectKey -> notificationId
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> findFailed() {
        LOG.debug("Notification.findFailed");
        return getSqlMapClientTemplate().queryForList("Notification.findFailed");
    }

    public void updateStatus(Map<String, Object> p) {
        LOG.debug("Notification.updateStatus p=" + p);
        getSqlMapClientTemplate().update("Notification.updateStatus", p);
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> findRecentLogs() {
        LOG.debug("Notification.findRecentLogs");
        return getSqlMapClientTemplate().queryForList("Notification.findRecentLogs");
    }
}
