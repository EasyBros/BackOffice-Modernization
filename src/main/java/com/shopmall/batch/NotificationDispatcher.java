package com.shopmall.batch;

import com.shopmall.dao.NotificationLogDao;
import com.shopmall.common.util.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Phase 5 NOTIFICATION DISPATCH HUB (★C7 static-ish coupling hub). Fans a single notification out to ONE of the
 * mock SMS/Email/Push @Component adapters by channel, judges SENT/FAILED from the canned adapter reply, and
 * PERSISTS a notification_log row (load-bearing -- deleting the persist or the adapter edge breaks the dead-letter
 * pipeline). The retry policy constants are static (scattered policy, C7/C6). NotificationBiz.dispatch delegates
 * here (in-tx external-ish call amplification, C1/C3). redispatch() is the retry-sweep entry: it re-sends a FAILED
 * row through the same adapter, bumps retry_cnt, and transitions to SENT or DEAD (dead-letter) at the cap.
 */
@Component
public class NotificationDispatcher {
    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(NotificationDispatcher.class);

    // C7/C6: static policy constants (scattered, not externalized).
    private static final int MAX_RETRY = 3;   // retry_cnt cap before DEAD (dead-letter)

    @Autowired private SmsAdapter smsAdapter;
    @Autowired private EmailAdapter emailAdapter;
    @Autowired private PushAdapter pushAdapter;
    @Autowired private NotificationLogDao notificationLogDao;

    // ctx IN: channel ('SMS'/'EMAIL'/'PUSH'), target, payload. Persists ONE notification_log row (SENT/FAILED).
    public String dispatch(Map<String, Object> ctx) {
        String channel = ctx.get("channel") == null ? "PUSH" : String.valueOf(ctx.get("channel"));
        String target = ctx.get("target") == null ? "" : String.valueOf(ctx.get("target"));
        String payload = ctx.get("payload") == null ? "" : String.valueOf(ctx.get("payload"));
        String reply = fanOut(channel, target, payload);
        String status = reply.endsWith("-OK") ? "SENT" : "FAILED";   // C6 magic status

        Map<String, Object> row = new HashMap<String, Object>();
        row.put("channel", channel);
        row.put("target", target);
        row.put("payload", payload);
        row.put("status", status);
        row.put("retryCnt", Integer.valueOf(0));
        row.put("createdAt", DateUtil.today());
        notificationLogDao.insertLog(row);   // load-bearing persist (C3) -> notification_id back into row
        LOG.info("dispatch channel=" + channel + " status=" + status + " reply=" + reply);
        return status;
    }

    // retry-sweep entry: re-send a FAILED row; bump retry_cnt; -> SENT or DEAD at the cap. row has UPPERCASE keys.
    public String redispatch(Map<String, Object> row) {
        long notificationId = ((Number) row.get("NOTIFICATION_ID")).longValue();
        String channel = String.valueOf(row.get("CHANNEL"));
        String target = String.valueOf(row.get("TARGET"));
        String payload = String.valueOf(row.get("PAYLOAD"));
        int retryCnt = row.get("RETRY_CNT") == null ? 0 : ((Number) row.get("RETRY_CNT")).intValue();
        retryCnt++;
        String reply = fanOut(channel, target, payload);
        String status;
        if (reply.endsWith("-OK")) {
            status = "SENT";
        } else if (retryCnt >= MAX_RETRY) {
            status = "DEAD";   // dead-letter (C6)
        } else {
            status = "FAILED";
        }
        Map<String, Object> p = new HashMap<String, Object>();
        p.put("notificationId", Long.valueOf(notificationId));
        p.put("status", status);
        p.put("retryCnt", Integer.valueOf(retryCnt));
        notificationLogDao.updateStatus(p);   // status transition + retry_cnt++ (load-bearing)
        LOG.info("redispatch id=" + notificationId + " retryCnt=" + retryCnt + " status=" + status);
        return status;
    }

    private String fanOut(String channel, String target, String payload) {
        if ("SMS".equals(channel)) return smsAdapter.send(target, payload);
        if ("EMAIL".equals(channel)) return emailAdapter.send(target, payload);
        return pushAdapter.send(target, payload);   // default PUSH (flaky -> dead-letter path)
    }
}
