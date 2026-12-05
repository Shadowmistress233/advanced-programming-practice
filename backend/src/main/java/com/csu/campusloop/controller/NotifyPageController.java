package com.csu.campusloop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class NotifyPageController {
    @GetMapping("/messages")
    public String page(Model model) {
        model.addAttribute("pageTitle", "消息中心 · Campus Loop");
        return "NotifyCenter";
    }
}
