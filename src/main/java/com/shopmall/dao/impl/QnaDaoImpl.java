package com.shopmall.dao.impl;

import com.shopmall.dao.QnaDao;
import com.ibatis.sqlmap.client.SqlMapClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ibatis.support.SqlMapClientDaoSupport;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class QnaDaoImpl extends SqlMapClientDaoSupport implements QnaDao {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(QnaDaoImpl.class);

    @Autowired
    public void init(SqlMapClient sqlMapClient) {
        super.setSqlMapClient(sqlMapClient);
    }

    // selectKey type="post" writes the generated qna_id back into the map under "qnaId"
    public void insertQna(Map<String, Object> q) {
        LOG.debug("Qna.insertQna q=" + q);
        getSqlMapClientTemplate().insert("Qna.insertQna", q);
    }

    public void updateAnswer(Map<String, Object> a) {
        LOG.debug("Qna.updateAnswer a=" + a);
        getSqlMapClientTemplate().update("Qna.updateAnswer", a);
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> findByProduct(long productId) {
        LOG.debug("Qna.findByProduct productId=" + productId);
        return getSqlMapClientTemplate().queryForList("Qna.findByProduct", productId);
    }
}
