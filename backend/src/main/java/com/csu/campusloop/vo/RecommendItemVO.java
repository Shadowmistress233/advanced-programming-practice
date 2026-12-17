package com.csu.campusloop.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** 首页复用检索卡片，只增加命中的分类编号和推荐理由。 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class RecommendItemVO extends ItemCardVO {
    private Integer categoryId;
    private String reason;

    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    @Override
    public String toString() {
        return "RecommendItemVO{id=" + getId() + ", categoryId=" + categoryId + "}";
    }
}
