package com.shopmall.dao.impl;

import com.shopmall.dao.ReturnDao;
import com.ibatis.sqlmap.client.SqlMapClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ibatis.support.SqlMapClientDaoSupport;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class ReturnDaoImpl extends SqlMapClientDaoSupport implements ReturnDao {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(ReturnDaoImpl.class);

    @Autowired
    public void init(SqlMapClient sqlMapClient) {
        super.setSqlMapClient(sqlMapClient);
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> findOrderForRefund(long orderId) {
        LOG.debug("Return.findOrderForRefund orderId=" + orderId);
        return (Map<String, Object>) getSqlMapClientTemplate().queryForObject("Return.findOrderForRefund", orderId);
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> checkEligibility(Map<String, Object> p) {
        LOG.debug("Return.checkEligibility p=" + p);
        return (Map<String, Object>) getSqlMapClientTemplate().queryForObject("Return.checkEligibility", p);
    }

    // selectKey type="post" writes the generated return_id back into the map under "returnId"
    public void insertReturn(Map<String, Object> r) {
        LOG.debug("Return.insertReturn r=" + r);
        getSqlMapClientTemplate().insert("Return.insertReturn", r);
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> findReturnsByMember(long memberId) {
        LOG.debug("Return.findReturnsByMember memberId=" + memberId);
        return getSqlMapClientTemplate().queryForList("Return.findReturnsByMember", memberId);
    }
}
