package com.shopmall.web;

import com.shopmall.service.ReviewService;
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
 * Review endpoints. GET is PUBLIC (no session); POST is session-guarded AND verified-purchase-gated
 * (C3/C4). Spring 3.2: METHOD-LEVEL @ResponseBody only (no @RestController / class-level @ResponseBody).
 */
@Controller
public class ReviewController {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(ReviewController.class);

    @Autowired private ReviewService reviewService;

    // public list + aggregate (no session). returns {reviews:[...], summary:{...}}.
    @RequestMapping(value = "/api/products/{id}/reviews", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> list(@PathVariable("id") long id) {
        Map<String, Object> r = new HashMap<String, Object>();
        r.put("reviews", reviewService.getReviews(id));
        r.put("summary", reviewService.getRatingSummary(id));
        return r;
    }

    // member-facing write; session-guarded, then verified-purchase-gated in the service.
    @RequestMapping(value = "/api/products/{id}/reviews", method = RequestMethod.POST)
    @ResponseBody
    @SuppressWarnings("unchecked")
    public Map<String, Object> write(@PathVariable("id") long id,
                                     @RequestBody(required = false) Map<String, Object> param,
                                     HttpSession session) {
        Map<String, Object> loginMember = (Map<String, Object>) session.getAttribute("loginMember");
        if (loginMember == null) {
            Map<String, Object> denied = new HashMap<String, Object>();
            denied.put("written", Boolean.FALSE);
            denied.put("reason", "login required");
            return denied;
        }
        if (param == null) param = new HashMap<String, Object>();
        param.put("productId", Long.valueOf(id));                 // PathVariable wins
        param.put("memberId", loginMember.get("memberId"));       // session-derived, never client-supplied
        LOG.info("POST /api/products/" + id + "/reviews memberId=" + loginMember.get("memberId"));
        return reviewService.writeReview(param);
    }
}
