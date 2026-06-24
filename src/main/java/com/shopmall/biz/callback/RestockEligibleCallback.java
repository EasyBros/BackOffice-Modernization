package com.shopmall.biz.callback;

import java.util.Map;

public interface RestockEligibleCallback {
    void onRestockEligibleComplete(Map<String, Object> ctx);
}
