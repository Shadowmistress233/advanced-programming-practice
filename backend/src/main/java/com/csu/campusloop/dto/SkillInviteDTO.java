package com.csu.campusloop.dto;

import jakarta.validation.constraints.Size;

/**
 * 技能互换邀约入参（POST /api/skills/{id}/invites）。
 *
 * <p>{@code id} 由 Controller 从路径参数注入；{@code message} 为空时使用默认文案。
 */
public class SkillInviteDTO {

    /** 路径参数：技能 ID。 */
    private Integer id;

    /** 邀约留言，≤ 200 字。 */
    @Size(max = 200, message = "邀约留言不能超过 200 字")
    private String message;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}