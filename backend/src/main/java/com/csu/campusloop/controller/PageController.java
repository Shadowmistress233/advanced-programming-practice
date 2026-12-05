package com.csu.campusloop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 通用 JSP 视图页面路由控制器（首页/登录/物品及社团、后台占位入口）。
 */
@Controller
public class PageController {

    @GetMapping({"/", "/index"})
    public String index(Model model) {
        model.addAttribute("pageTitle", "闲置广场 · Campus Loop");
        return "index";
    }

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("pageTitle", "登录 · Campus Loop");
        return "login";
    }

    @GetMapping("/items/publish")
    public String publishItem(Model model) {
        model.addAttribute("pageTitle", "发布闲置 · Campus Loop");
        return "items/publish";
    }

    @GetMapping("/items/mine")
    public String myItems(Model model) {
        model.addAttribute("pageTitle", "我的闲置 · Campus Loop");
        return "items/mine";
    }

    @GetMapping("/items/{id}")
    public String itemDetail(@PathVariable("id") Integer id, Model model) {
        model.addAttribute("pageTitle", "物品详情 · Campus Loop");
        model.addAttribute("itemId", id);
        return "items/detail";
    }

    @GetMapping("/club/donations")
    public String clubDonations(Model model) {
        model.addAttribute("pageTitle", "社团受捐台 · Campus Loop");
        return "club/donations";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("pageTitle", "管理审核台 · Campus Loop");
        return "admin/dashboard";
    }
}
