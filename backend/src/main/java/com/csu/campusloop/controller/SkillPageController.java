package com.csu.campusloop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 技能交换页面路由（模块 04 对应 JSP 入口：[UI-10] 技能大厅、[UI-11] 技能详情、发布技能）。
 */
@Controller
public class SkillPageController {

    @GetMapping("/skills")
    public String skillHall(Model model) {
        model.addAttribute("pageTitle", "技能大厅 · Campus Loop");
        return "skills/list";
    }

    /**
     * 发布/编辑页：{@code skillId} 在服务端显式解析为 Integer 再进 Model，
     * 页面只接触数字，杜绝把原始 query 串拼进 &lt;script&gt; 造成的反射型 XSS；
     * 非正整数（含非法字符串）一律按“新建”处理，不把 JSON 错误体返回给页面请求。
     */
    @GetMapping("/skills/publish")
    public String publishSkill(@RequestParam(value = "skillId", required = false) String skillIdRaw, Model model) {
        model.addAttribute("pageTitle", "发布技能 · Campus Loop");
        model.addAttribute("skillId", parsePositiveInt(skillIdRaw));
        return "skills/publish";
    }

    private Integer parsePositiveInt(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            int value = Integer.parseInt(raw.trim());
            return value > 0 ? value : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    @GetMapping("/skills/{id}")
    public String skillDetail(@PathVariable("id") Integer id, Model model) {
        model.addAttribute("pageTitle", "技能详情 · Campus Loop");
        model.addAttribute("skillId", id);
        return "skills/detail";
    }
}