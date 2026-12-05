package com.csu.campusloop.vo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 技能详情出参（GET /api/skills/{id}），含与当前登录用户的双向互补判定。
 *
 * <p>两档互补口径并存，便于前端分层展示：
 * <ul>
 *   <li>{@code complementary}：<b>双向</b>命中（我需要的对方能提供 且 我需要技能对方也需要我的技能），
 *       对齐《03-05》四（四）3 的“高度互补”判定；</li>
 *   <li>{@code highlyComplementary}：<b>任一方向</b>命中即置真，对齐 04-01 提示词第 3 条的判据，
 *       作为“有互换空间”的弱提示。</li>
 * </ul>
 * {@code matchTags} 返回命中的技能名（去空格、全角转半角、忽略大小写后比较，展示原名），
 * 页面角标的判定依据完全可解释，不做语义相似度黑箱计算。
 */
public class SkillDetailVO {

    private Integer skillId;
    private Integer userId;
    private String publisherName;
    private String publisherCollege;
    private Integer publisherCreditScore;
    private String publisherCreditLevel;

    private String skillName;
    private Integer skillType;
    private String skillTypeText;
    private String level;
    private String expectSkill;
    private String description;
    private Integer status;
    private LocalDateTime createTime;

    /** 是否为当前登录用户本人发布的技能（本人技能展示编辑/关闭入口，不展示邀约入口）。 */
    private boolean owner;
    /** 双向互补标识（对齐 DDD）。 */
    private boolean complementary;
    /** 任一方向命中的弱互补标识（对齐 04-01 提示词）。 */
    private boolean highlyComplementary;
    /** 命中的技能名列表，作为“高度互补”角标的展示依据。 */
    private List<String> matchTags = new ArrayList<>();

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

    public String getPublisherCreditLevel() {
        return publisherCreditLevel;
    }

    public void setPublisherCreditLevel(String publisherCreditLevel) {
        this.publisherCreditLevel = publisherCreditLevel;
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

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public boolean isOwner() {
        return owner;
    }

    public void setOwner(boolean owner) {
        this.owner = owner;
    }

    public boolean isComplementary() {
        return complementary;
    }

    public void setComplementary(boolean complementary) {
        this.complementary = complementary;
    }

    public boolean isHighlyComplementary() {
        return highlyComplementary;
    }

    public void setHighlyComplementary(boolean highlyComplementary) {
        this.highlyComplementary = highlyComplementary;
    }

    public List<String> getMatchTags() {
        return matchTags;
    }

    public void setMatchTags(List<String> matchTags) {
        this.matchTags = matchTags;
    }
}