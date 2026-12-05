package com.csu.campusloop.vo;

/**
 * 技能互换邀约出参（POST /api/skills/{id}/invites → inviteSent）。
 */
public class SkillInviteResultVO {

    private boolean inviteSent;

    public SkillInviteResultVO() {
    }

    public SkillInviteResultVO(boolean inviteSent) {
        this.inviteSent = inviteSent;
    }

    public boolean isInviteSent() {
        return inviteSent;
    }

    public void setInviteSent(boolean inviteSent) {
        this.inviteSent = inviteSent;
    }
}