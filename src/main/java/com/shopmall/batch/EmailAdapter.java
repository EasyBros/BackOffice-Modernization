package com.shopmall.batch;

import org.springframework.stereotype.Component;

/**
 * Phase 5 in-process Email adapter MOCK. Canned status string + simulated latency. NO real network/SDK/file.
 */
@Component
public class EmailAdapter {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(EmailAdapter.class);

    public String send(String target, String payload) {
        try { Thread.sleep(20); } catch (InterruptedException e) { LOG.warn("EMAIL sleep interrupted", e); }
        LOG.info("EMAIL-> target=" + target);
        return "EMAIL-OK";   // canned (C6)
    }
}
