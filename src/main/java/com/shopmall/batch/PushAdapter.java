package com.shopmall.batch;

import org.springframework.stereotype.Component;

/**
 * Phase 5 in-process Push adapter MOCK. Canned status + simulated latency, but DELIBERATELY FLAKY: payloads whose
 * length is odd are reported "PUSH-FAIL" (deterministic) so the dead-letter path is genuinely exercised (the
 * dispatch hub persists FAILED, and NotificationRetryJob re-sends -> SENT or DEAD). NO real network/SDK/file.
 */
@Component
public class PushAdapter {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(PushAdapter.class);

    public String send(String target, String payload) {
        try { Thread.sleep(20); } catch (InterruptedException e) { LOG.warn("PUSH sleep interrupted", e); }
        // deterministic flakiness (C6 magic rule): odd-length payload -> simulated push failure -> dead-letter path
        boolean fail = payload != null && (payload.length() % 2 == 1);
        LOG.info("PUSH-> target=" + target + " fail=" + fail);
        return fail ? "PUSH-FAIL" : "PUSH-OK";   // canned (C6)
    }
}
