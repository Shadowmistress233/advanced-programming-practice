package com.csu.campusloop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 双模式流转页面路由（模块 03 对应 JSP 入口：[UI-07] 发起交换、[UI-08] 流转单详情、我的流转）。
 *
 * <p>独立于公共骨架 {@code PageController}，避免与项目负责人维护的骨架路由文件产生冲突。
 */
@Controller
public class ExchangeOrderPageController {

    @GetMapping("/orders/create")
    public String createOrder(@RequestParam(value = "itemId", required = false) Integer itemId, Model model) {
        model.addAttribute("pageTitle", "发起交换 · Campus Loop");
        model.addAttribute("itemId", itemId);
        return "orders/create";
    }

    @GetMapping("/orders/mine")
    public String myOrders(Model model) {
        model.addAttribute("pageTitle", "我的流转 · Campus Loop");
        return "orders/mine";
    }

    @GetMapping("/orders/{id}")
    public String orderDetail(@PathVariable("id") Integer id, Model model) {
        model.addAttribute("pageTitle", "流转单详情 · Campus Loop");
        model.addAttribute("orderId", id);
        return "orders/detail";
    }
}