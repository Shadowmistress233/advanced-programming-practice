package com.csu.campusloop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaEntryController {

    @GetMapping("/")
    public String root() {
        return "forward:/index.html";
    }

    @GetMapping("/login")
    public String login() {
        return "redirect:/#/login";
    }

    @GetMapping("/index")
    public String home() {
        return "redirect:/#/home";
    }
}
