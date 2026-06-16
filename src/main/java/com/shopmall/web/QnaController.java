package com.shopmall.web;

import com.shopmall.service.QnaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Q&A endpoints. GET public; POST .../qna session-guarded; POST /api/qna/{id}/answer is INTENTIONALLY
 * UNSECURED (C4, no session/role check). Spring 3.2: METHOD-LEVEL @ResponseBody only.
 */
@Controller
public class QnaController {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(QnaController.class);

    @Autowired private QnaService qnaService;

    @RequestMapping(value = "/api/products/{id}/qna", method = RequestMethod.GET)
    @ResponseBody
    public List<Map<String, Object>> list(@PathVariable("id") long id) {
        return qnaService.getQna(id);
    }

    @RequestMapping(value = "/api/products/{id}/qna", method = RequestMethod.POST)
    @ResponseBody
    @SuppressWarnings("unchecked")
    public Map<String, Object> ask(@PathVariable("id") long id,
                                   @RequestBody(required = false) Map<String, Object> param,
                                   HttpSession session) {
        Map<String, Object> loginMember = (Map<String, Object>) session.getAttribute("loginMember");
        if (loginMember == null) {
            Map<String, Object> denied = new HashMap<String, Object>();
            denied.put("asked", Boolean.FALSE);
            denied.put("reason", "login required");
            return denied;
        }
        if (param == null) param = new HashMap<String, Object>();
        param.put("productId", Long.valueOf(id));
        param.put("memberId", loginMember.get("memberId"));
        LOG.info("POST /api/products/" + id + "/qna memberId=" + loginMember.get("memberId"));
        return qnaService.ask(param);
    }

    // INTENTIONALLY UNSECURED (C4): no session/role check (period-authentic broken access). Re-enters
    // NotificationBiz to persist a PUSH row.
    @RequestMapping(value = "/api/qna/{id}/answer", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> answer(@PathVariable("id") long id,
                                      @RequestBody(required = false) Map<String, Object> param) {
        if (param == null) param = new HashMap<String, Object>();
        param.put("qnaId", Long.valueOf(id));
        LOG.info("POST /api/qna/" + id + "/answer (unsecured op)");
        return qnaService.answer(param);
    }
}
