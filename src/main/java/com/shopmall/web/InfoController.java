package com.shopmall.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@Controller
public class InfoController {

    @RequestMapping(value = "/notice", method = RequestMethod.GET)
    public String notice() {
        return "notice"; // -> /WEB-INF/jsp/notice.jsp
    }

    @RequestMapping(value = "/faq", method = RequestMethod.GET)
    public String faq() {
        return "faq"; // -> /WEB-INF/jsp/faq.jsp
    }
}
