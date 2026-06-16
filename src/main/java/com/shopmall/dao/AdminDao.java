package com.shopmall.dao;

import java.util.List;
import java.util.Map;

public interface AdminDao {
    // mock-auth lookup -> UPPERCASE keys (ADMIN_ID/LOGIN_ID/NAME/ROLE); null when login id is unknown
    Map<String, Object> findByLoginId(String loginId);
    List<Map<String, Object>> listAdmins();
}
