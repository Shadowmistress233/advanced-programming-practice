package com.csu.campusloop.entity;

import java.time.LocalDateTime;

/**
 * 技能实体（对应表 skill）。
 */
public class Skill {
    private Integer id;
    private Integer userId;
    private String skillName;
    private Integer skillType;
    private String level;
    private String description;
    private String expectSkill;
    private Integer status;
    private LocalDateTime createTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }
    public Integer getSkillType() { return skillType; }
    public void setSkillType(Integer skillType) { this.skillType = skillType; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getExpectSkill() { return expectSkill; }
    public void setExpectSkill(String expectSkill) { this.expectSkill = expectSkill; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    @Override
    public String toString() {
        return "Skill{id=" + id + ", userId=" + userId + ", skillName='" + skillName
                + "', skillType=" + skillType + ", status=" + status + "}";
    }
}
