package com.csu.campusloop.vo;

import java.time.LocalDateTime;

/**
 * 技能大厅列表项（GET /api/skills 的 PageInfo&lt;SkillVO&gt; 元素）。
 */
public class SkillVO {

    private Integer skillId;
    private Integer userId;
    private String publisherName;
    private String publisherCollege;
    private Integer publisherCreditScore;

    private String skillName;
    private Integer skillType;
    private String skillTypeText;
    private String level;
    private String expectSkill;

    private LocalDateTime createTime;

    public Integer getSkillId() {
        return skillId;
    }

    public void setSkillId(Integer skillId) {
        this.skillId = skillId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getPublisherName() {
        return publisherName;
    }

    public void setPublisherName(String publisherName) {
        this.publisherName = publisherName;
    }

    public String getPublisherCollege() {
        return publisherCollege;
    }

    public void setPublisherCollege(String publisherCollege) {
        this.publisherCollege = publisherCollege;
    }

    public Integer getPublisherCreditScore() {
        return publisherCreditScore;
    }

    public void setPublisherCreditScore(Integer publisherCreditScore) {
        this.publisherCreditScore = publisherCreditScore;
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

    public String getSkillTypeText() {
        return skillTypeText;
    }

    public void setSkillTypeText(String skillTypeText) {
        this.skillTypeText = skillTypeText;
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

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}