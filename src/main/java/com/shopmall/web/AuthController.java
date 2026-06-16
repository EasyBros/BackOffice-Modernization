package com.shopmall.web;

import com.shopmall.common.util.ValidationUtil;
import com.shopmall.dao.MemberDao;
import com.shopmall.service.MemberExtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

@Controller
public class AuthController {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(AuthController.class);

    @Autowired
    private MemberDao memberDao;

    @Autowired
    private MemberExtService memberExtService;   // Phase 2 (C): wishlist/address/recent panels

    @RequestMapping(value = "/login", method = RequestMethod.GET)
    public String loginForm() {
        return "login";
    }

    @RequestMapping(value = "/login", method = RequestMethod.POST)
    public String login(@RequestParam("loginId") String loginId,
                        @RequestParam(value = "password", required = false) String password,
                        HttpSession session, RedirectAttributes ra) {
        // password is intentionally ignored -- no real auth in this sample app
        if (ValidationUtil.isBlank(loginId)) {
            return "redirect:/login?error=1";
        }
        Map<String, Object> member = memberDao.findByLoginId(loginId);
        if (member == null) {
            return "redirect:/login?error=1";
        }

        Map<String, Object> loginMember = new HashMap<String, Object>();
        loginMember.put("memberId", member.get("MEMBER_ID"));
        loginMember.put("loginId", member.get("LOGIN_ID"));
        loginMember.put("name", member.get("NAME"));
        loginMember.put("grade", member.get("GRADE"));
        loginMember.put("point", member.get("POINT"));
        session.setAttribute("loginMember", loginMember);

        return "redirect:/";
    }

    @RequestMapping(value = "/logout", method = RequestMethod.GET)
    public String logout(HttpSession session, RedirectAttributes ra) {
        session.invalidate();
        return "redirect:/";
    }

    @RequestMapping(value = "/join", method = RequestMethod.GET)
    public String joinForm() {
        return "join";
    }

    @RequestMapping(value = "/join", method = RequestMethod.POST)
    public String join(@RequestParam("loginId") String loginId,
                       @RequestParam("name") String name,
                       HttpSession session, RedirectAttributes ra) {
        if (ValidationUtil.isBlank(loginId) || ValidationUtil.isBlank(name)) {
            return "redirect:/join?error=1";
        }
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("loginId", loginId);
        param.put("name", name);
        // route the join through the DAO's create-if-absent orchestration
        // (internally findByLoginId-or-insert); for a new login id this still
        // inserts grade C / point 0 and writes "memberId" back into param.
        Map<String, Object> created = memberDao.findByLoginIdOrCreate(param);

        Map<String, Object> loginMember = new HashMap<String, Object>();
        // prefer the freshly-loaded row's MEMBER_ID, fall back to the selectKey value in param
        Object memberId = (created != null && created.get("MEMBER_ID") != null)
                ? created.get("MEMBER_ID") : param.get("memberId");
        loginMember.put("memberId", memberId);
        loginMember.put("loginId", loginId);
        loginMember.put("name", name);
        loginMember.put("grade", "C");
        loginMember.put("point", Integer.valueOf(0));
        session.setAttribute("loginMember", loginMember);

        // post-signup hook: award the persisted welcome bonus (new member point 0 -> 1000)
        // through the DAO. Also exercises the DAO->Biz.earnPoint upward edge. The persisted
        // balance change is the genuine effect; reflect it in the session. Defensive: never fail join.
        try {
            if (memberId != null) {
                long newMemberId = ((Number) memberId).longValue();
                int balance = memberDao.loadAndAwardSignupBonus(newMemberId);
                loginMember.put("point", Integer.valueOf(balance));
            }
        } catch (Exception e) {
            LOG.warn("join signup bonus hook failed loginId=" + loginId, e);
        }

        return "redirect:/";
    }

    @RequestMapping(value = "/mypage", method = RequestMethod.GET)
    @SuppressWarnings("unchecked")
    public String mypage(Model model, HttpSession session, RedirectAttributes ra) {
        Map<String, Object> loginMember = (Map<String, Object>) session.getAttribute("loginMember");
        if (loginMember == null) {
            return "redirect:/login";
        }

        long memberId = ((Number) loginMember.get("memberId")).longValue();
        Map<String, Object> member = memberDao.findById(memberId);
        model.addAttribute("member", member);

        // additive: point summary + grade benefit panels (currently ignored by mypage.jsp)
        Map<String, Object> pointSummary = memberDao.findPointSummary(memberId);
        Map<String, Object> gradeBenefit = memberDao.findGradeBenefit(memberId);
        model.addAttribute("pointSummary", pointSummary);
        model.addAttribute("gradeBenefit", gradeBenefit);

        // Phase 2 (C): wishlist (with price-drop annotation) / address / recently-viewed summary panels.
        model.addAttribute("wishlist", memberExtService.getWishlist(memberId));
        model.addAttribute("addresses", memberExtService.getAddresses(memberId));
        model.addAttribute("recentViews", memberExtService.getRecentViews(memberId, 5));
        LOG.debug("mypage memberId=" + memberId + " gradeBenefit=" + gradeBenefit);

        return "mypage";
    }
}
