package com.shopmall.dao.impl;

import com.shopmall.dao.AdminDao;
import com.ibatis.sqlmap.client.SqlMapClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ibatis.support.SqlMapClientDaoSupport;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class AdminDaoImpl extends SqlMapClientDaoSupport implements AdminDao {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(AdminDaoImpl.class);

    @Autowired
    public void init(SqlMapClient sqlMapClient) {
        super.setSqlMapClient(sqlMapClient);
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> findByLoginId(String loginId) {
        LOG.debug("Admin.findByLoginId loginId=" + loginId);
        return (Map<String, Object>) getSqlMapClientTemplate().queryForObject("Admin.findByLoginId", loginId);
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> listAdmins() {
        LOG.debug("Admin.listAdmins");
        return getSqlMapClientTemplate().queryForList("Admin.listAdmins");
    }
}
