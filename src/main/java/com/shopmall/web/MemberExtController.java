package com.shopmall.web;

import com.shopmall.service.MemberExtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

/**
 * Member-facing address-book / wishlist screens (session-guarded, view-returning, like MyOrderController).
 * Wishlist add snapshots the current price; the wishlist panel renders price-drop badges via WishlistBiz.
 * Address book is a saved-address convenience that NEVER feeds the baseline order calls.
 */
@Controller
public class MemberExtController {

    private static final org.apache.log4j.Logger LOG = org.apache.log4j.Logger.getLogger(MemberExtController.class);

    @Autowired private MemberExtService memberExtService;

    @SuppressWarnings("unchecked")
    private Long memberIdOf(HttpSession session) {
        Map<String, Object> loginMember = (Map<String, Object>) session.getAttribute("loginMember");
        if (loginMember == null || loginMember.get("memberId") == null) return null;
        return Long.valueOf(((Number) loginMember.get("memberId")).longValue());
    }

    // ----- wishlist -----
    @RequestMapping(value = "/mypage/wishlist", method = RequestMethod.GET)
    @SuppressWarnings("unchecked")
    public String wishlist(Model model, HttpSession session) {
        Long memberId = memberIdOf(session);
        if (memberId == null) return "redirect:/login";
        model.addAttribute("wishlist", memberExtService.getWishlist(memberId.longValue()));
        model.addAttribute("member", session.getAttribute("loginMember"));
        return "mypage/wishlist";
    }

    @RequestMapping(value = "/mypage/wishlist/add", method = RequestMethod.POST)
    public String addWishlist(@RequestParam("productId") long productId, HttpSession session) {
        Long memberId = memberIdOf(session);
        if (memberId == null) return "redirect:/login";
        memberExtService.addWishlist(memberId.longValue(), productId);
        return "redirect:/mypage/wishlist";
    }

    @RequestMapping(value = "/mypage/wishlist/remove", method = RequestMethod.POST)
    public String removeWishlist(@RequestParam("wishlistId") long wishlistId, HttpSession session) {
        Long memberId = memberIdOf(session);
        if (memberId == null) return "redirect:/login";
        memberExtService.removeWishlist(memberId.longValue(), wishlistId);
        return "redirect:/mypage/wishlist";
    }

    // ----- address book -----
    @RequestMapping(value = "/mypage/address", method = RequestMethod.GET)
    public String address(Model model, HttpSession session) {
        Long memberId = memberIdOf(session);
        if (memberId == null) return "redirect:/login";
        model.addAttribute("addresses", memberExtService.getAddresses(memberId.longValue()));
        model.addAttribute("member", session.getAttribute("loginMember"));
        return "mypage/address";
    }

    @RequestMapping(value = "/mypage/address/add", method = RequestMethod.POST)
    public String addAddress(@RequestParam(value = "label", required = false) String label,
                             @RequestParam(value = "recipient", required = false) String recipient,
                             @RequestParam(value = "zipcode", required = false) String zipcode,
                             @RequestParam(value = "address", required = false) String address,
                             HttpSession session) {
        Long memberId = memberIdOf(session);
        if (memberId == null) return "redirect:/login";
        Map<String, Object> param = new HashMap<String, Object>();
        param.put("memberId", memberId);
        param.put("label", label);
        param.put("recipient", recipient);
        param.put("zipcode", zipcode);
        param.put("address", address);
        memberExtService.addAddress(param);
        return "redirect:/mypage/address";
    }

    @RequestMapping(value = "/mypage/address/remove", method = RequestMethod.POST)
    public String removeAddress(@RequestParam("addressId") long addressId, HttpSession session) {
        Long memberId = memberIdOf(session);
        if (memberId == null) return "redirect:/login";
        memberExtService.removeAddress(memberId.longValue(), addressId);
        return "redirect:/mypage/address";
    }
}
