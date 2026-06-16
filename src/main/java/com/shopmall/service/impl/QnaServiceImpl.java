package com.shopmall.service.impl;

import com.shopmall.biz.NotificationBiz;
import com.shopmall.dao.QnaDao;
import com.shopmall.service.QnaService;
import com.shopmall.common.util.DateUtil;
import com.shopmall.common.util.ValidationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Q&A service. ask() writes a PENDING row (answer_body NULL). answer() is an INTENTIONALLY UNSECURED op
 * (C4: no owner/role check, mirror of MyOrderController.checkOwnership's warn-only tone) that, INSIDE the
 * tx-advised service, updates the answer AND re-enters NotificationBiz.notifyQnaAnswered to persist ONE
 * order_audit PUSH row (genuine cross-domain re-entry, C3/C4). It does NOT call notifyPaid, so no
 * re-charge/re-earn -> baseline untouched. service.impl.*ServiceImpl -> REQUIRED tx.
 */
@Service
public class QnaServiceImpl implements QnaService {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(QnaServiceImpl.class);

    @Autowired private QnaDao qnaDao;
    @Autowired private NotificationBiz notificationBiz;   // re-entry into the notification domain (C3/C4)

    public List<Map<String, Object>> getQna(long productId) {
        return qnaDao.findByProduct(productId);
    }

    public Map<String, Object> ask(Map<String, Object> param) {
        LOG.debug("ask param=" + param);
        long productId = ValidationUtil.toLong(param.get("productId"));
        long memberId = ValidationUtil.toLong(param.get("memberId"));
        String question = param.get("question") == null ? "" : String.valueOf(param.get("question"));

        Map<String, Object> result = new HashMap<String, Object>();
        if (ValidationUtil.isBlank(question)) {
            result.put("asked", Boolean.FALSE);
            result.put("reason", "question required");
            return result;
        }

        Map<String, Object> row = new HashMap<String, Object>();
        row.put("productId", Long.valueOf(productId));
        row.put("memberId", Long.valueOf(memberId));
        row.put("question", question);
        row.put("secretYn", "N");
        row.put("askedAt", DateUtil.today());
        qnaDao.insertQna(row);   // answer_body NULL -> PENDING

        result.put("asked", Boolean.TRUE);
        result.put("qnaId", row.get("qnaId"));
        result.put("status", "PENDING");
        LOG.info("ask done productId=" + productId + " qnaId=" + row.get("qnaId"));
        return result;
    }

    public Map<String, Object> answer(Map<String, Object> param) {
        LOG.debug("answer param=" + param);
        // INTENTIONAL C4: no owner/role check here (period-authentic broken access). Just persist + notify.
        long qnaId = ValidationUtil.toLong(param.get("qnaId"));
        long memberId = ValidationUtil.toLong(param.get("memberId"));   // may be 0 if absent (answerer not enforced)
        String answerBody = param.get("answerBody") == null ? "" : String.valueOf(param.get("answerBody"));
        String today = DateUtil.today();

        Map<String, Object> result = new HashMap<String, Object>();
        if (ValidationUtil.isBlank(answerBody)) {
            result.put("answered", Boolean.FALSE);
            result.put("reason", "answer body required");
            return result;
        }

        Map<String, Object> up = new HashMap<String, Object>();
        up.put("qnaId", Long.valueOf(qnaId));
        up.put("answerBody", answerBody);
        up.put("answeredAt", today);
        qnaDao.updateAnswer(up);

        // RE-ENTRY (C3/C4): persist a PUSH notification row via NotificationBiz (NOT notifyPaid).
        Map<String, Object> ctx = new HashMap<String, Object>();
        ctx.put("memberId", memberId == 0 ? null : Long.valueOf(memberId));
        ctx.put("orderDate", today);
        ctx.put("payload", "QNA-ANSWERED qnaId=" + qnaId);
        notificationBiz.notifyQnaAnswered(ctx);

        result.put("answered", Boolean.TRUE);
        result.put("qnaId", Long.valueOf(qnaId));
        result.put("status", "ANSWERED");
        result.put("notified", Boolean.TRUE);
        LOG.info("answer done qnaId=" + qnaId + " notified=true");
        return result;
    }
}
