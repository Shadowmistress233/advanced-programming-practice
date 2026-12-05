package com.csu.campusloop.controller;

import com.csu.campusloop.aspect.OperLog;
import com.csu.campusloop.dto.SkillInviteDTO;
import com.csu.campusloop.dto.SkillQuery;
import com.csu.campusloop.dto.SkillSaveDTO;
import com.csu.campusloop.service.SkillService;
import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.PageResult;
import com.csu.campusloop.vo.Result;
import com.csu.campusloop.vo.SkillDetailVO;
import com.csu.campusloop.vo.SkillInviteResultVO;
import com.csu.campusloop.vo.SkillStatusVO;
import com.csu.campusloop.vo.SkillVO;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 技能交换接口控制器（模块 04：#12 发布/编辑/关闭、#13 大厅筛选、#14 详情、#15 邀约）。
 */
@RestController
@RequestMapping("/api/skills")
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    @OperLog(type = "SKILL_SAVE", desc = "发布、编辑或关闭技能")
    @PostMapping
    public Result<SkillStatusVO> save(@Valid @RequestBody SkillSaveDTO dto, HttpSession session) {
        LoginUser current = (LoginUser) session.getAttribute(LoginUser.SESSION_KEY);
        return Result.ok(skillService.save(dto, current));
    }

    @GetMapping
    public Result<PageResult<SkillVO>> page(SkillQuery query) {
        return Result.ok(skillService.page(query));
    }

    @GetMapping("/{id}")
    public Result<SkillDetailVO> detail(@PathVariable("id") Integer id, HttpSession session) {
        LoginUser current = (LoginUser) session.getAttribute(LoginUser.SESSION_KEY);
        return Result.ok(skillService.detail(id, current));
    }

    @OperLog(type = "SKILL_INVITE", desc = "发起技能互换邀约")
    @PostMapping("/{id}/invites")
    public Result<SkillInviteResultVO> invite(@PathVariable("id") Integer id,
                                              @Valid @RequestBody SkillInviteDTO dto,
                                              HttpSession session) {
        LoginUser current = (LoginUser) session.getAttribute(LoginUser.SESSION_KEY);
        dto.setId(id);
        return Result.ok(skillService.invite(id, dto, current));
    }
}