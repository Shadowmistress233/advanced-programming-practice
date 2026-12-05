package com.csu.campusloop.dto;

import jakarta.validation.constraints.Size;

/**
 * 发布 / 编辑 / 关闭技能三合一入参（POST /api/skills）。
 *
 * <p>{@code skillId} 为空即新增；非空且 {@code status = 0} 即关闭（关闭只要求 ID，故不强制技能名必填，
 * 必填校验在 Service 内按“新增/编辑”分支判定）；{@code skillType} 发布后不可修改。
 */
public class SkillSaveDTO {

    /** 为空表示新增，非空表示编辑或关闭本人技能。 */
    private Integer skillId;

    /** 技能名称，≤ 50 字。 */
    @Size(max = 50, message = "技能名称不能超过 50 字")
    private String skillName;

    /** 技能类型：1 我能提供 / 2 我需要（发布后不可修改）。 */
    private Integer skillType;

    /** 熟练度：入门 / 熟练 / 精通。 */
    @Size(max = 20, message = "熟练度取值过长")
    private String level;

    /** 期望交换内容，≤ 100 字。 */
    @Size(max = 100, message = "期望交换内容不能超过 100 字")
    private String expectSkill;

    /** 服务时间与说明，≤ 500 字。 */
    @Size(max = 500, message = "服务说明不能超过 500 字")
    private String description;

    /** 1 有效 / 0 已关闭。 */
    private Integer status;

    public Integer getSkillId() {
        return skillId;
    }

    public void setSkillId(Integer skillId) {
        this.skillId = skillId;
    }

    public String getSkillName() {
        return skillName;
    }

    public void setSkillName(String skillName) {
        this.skillName = skillName;
    }

    public Integer getSkillType() {
        return skillType;
    }

    public void setSkillType(Integer skillType) {
        this.skillType = skillType;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getExpectSkill() {
        return expectSkill;
    }

    public void setExpectSkill(String expectSkill) {
        this.expectSkill = expectSkill;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}