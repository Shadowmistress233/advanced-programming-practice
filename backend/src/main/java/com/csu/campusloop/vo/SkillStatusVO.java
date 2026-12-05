package com.csu.campusloop.vo;

/**
 * 技能发布 / 编辑 / 关闭出参（POST /api/skills → skillId, status）。
 */
public class SkillStatusVO {

    private Integer skillId;
    private Integer status;
    private String statusText;

    public SkillStatusVO() {
    }

    public SkillStatusVO(Integer skillId, Integer status) {
        this.skillId = skillId;
        this.status = status;
        this.statusText = textOf(status);
    }

    private static String textOf(Integer status) {
        if (Integer.valueOf(1).equals(status)) {
            return "有效";
        }
        return Integer.valueOf(0).equals(status) ? "已关闭" : "未知状态";
    }

    public Integer getSkillId() {
        return skillId;
    }

    public void setSkillId(Integer skillId) {
        this.skillId = skillId;
        this.statusText = textOf(status);
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
        this.statusText = textOf(status);
    }

    public String getStatusText() {
        return statusText;
    }

    public void setStatusText(String statusText) {
        this.statusText = statusText;
    }
}