package com.shopmall.dao;

import java.util.List;
import java.util.Map;

public interface QnaDao {
    // selectKey writes the generated qna_id back into the map under "qnaId"; answer_body left NULL = PENDING
    void insertQna(Map<String, Object> q);
    // param: qnaId, answerBody, answeredAt
    void updateAnswer(Map<String, Object> a);
    // C2: STATUS_LABEL decoded in SQL (PENDING/ANSWERED)
    List<Map<String, Object>> findByProduct(long productId);
}
