package com.shopmall.service;

import java.util.List;
import java.util.Map;

public interface QnaService {
    List<Map<String, Object>> getQna(long productId);
    // param: productId, memberId, question -> writes a PENDING row
    Map<String, Object> ask(Map<String, Object> param);
    // param: qnaId, answerBody -> answers (UNSECURED op, C4) + re-enters NotificationBiz (PUSH row)
    Map<String, Object> answer(Map<String, Object> param);
}
