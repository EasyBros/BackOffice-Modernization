package com.shopmall.batch;

import org.springframework.stereotype.Component;

/**
 * Phase 5 in-process SMS adapter MOCK. NO real network / SDK / file -- returns a canned status string after a
 * simulated round-trip latency (Thread.sleep). Neutral/fictional. Fanned out to by NotificationDispatcher (C7).
 */
@Component
public class SmsAdapter {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(SmsAdapter.class);

    public String send(String target, String payload) {
        try { Thread.sleep(20); } catch (InterruptedException e) { LOG.warn("SMS sleep interrupted", e); }
        LOG.info("SMS-> target=" + target);
        return "SMS-OK";   // canned (C6)
    }
}
