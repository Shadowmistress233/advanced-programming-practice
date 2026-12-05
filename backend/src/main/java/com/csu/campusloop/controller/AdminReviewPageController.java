package com.csu.campusloop.controller;

import com.csu.campusloop.util.PermissionUtil;
import com.csu.campusloop.vo.LoginUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.SessionAttribute;

@Controller
public class AdminReviewPageController {
    @GetMapping("/admin/review")
    public String review(@SessionAttribute(name = LoginUser.SESSION_KEY, required = false) LoginUser admin, Model model) {
        PermissionUtil.checkRole(admin, "admin");
        model.addAttribute("pageTitle", "后台审核 · Campus Loop");
        return "admin/AdminReview";
    }
}
