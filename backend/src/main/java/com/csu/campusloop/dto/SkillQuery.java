package com.csu.campusloop.dto;

/**
 * 技能大厅筛选入参（GET /api/skills）。
 *
 * <p>仅支持名称/期望内容的模糊匹配、类型与熟练度的等值过滤；排序固定为发布时间倒序，不暴露排序字段。
 */
public class SkillQuery extends PageQuery {

    /** 关键词：同时匹配技能名称与期望交换内容。 */
    private String keyword;

    /** 1 我能提供 / 2 我需要。 */
    private Integer skillType;

    /** 入门 / 熟练 / 精通。 */
    private String level;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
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
}