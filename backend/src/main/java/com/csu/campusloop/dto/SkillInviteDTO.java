package com.csu.campusloop.dto;

import jakarta.validation.constraints.Size;

/**
 * 技能互换邀约入参（POST /api/skills/{id}/invites），{@code message} 为空时使用默认文案。
 */
public class SkillInviteDTO {

    @Size(max = 200, message = "邀约留言不能超过 200 字")
    private String message;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}