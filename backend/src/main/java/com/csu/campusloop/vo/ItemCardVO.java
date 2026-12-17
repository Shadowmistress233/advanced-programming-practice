package com.csu.campusloop.vo;

import java.math.BigDecimal;

/** 检索结果中的物品卡片。 */
public class ItemCardVO {

    private Integer id;
    private String title;
    private String categoryName;
    private String coverUrl;
    private BigDecimal price;
    private String tradeMode;
    private String campus;
    private String conditionLevel;
    private Integer viewCount;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getTradeMode() {
        return tradeMode;
    }

    public void setTradeMode(String tradeMode) {
        this.tradeMode = tradeMode;
    }

    public String getCampus() {
        return campus;
    }

    public void setCampus(String campus) {
        this.campus = campus;
    }

    public String getConditionLevel() {
        return conditionLevel;
    }

    public void setConditionLevel(String conditionLevel) {
        this.conditionLevel = conditionLevel;
    }

    public Integer getViewCount() {
        return viewCount;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }

    @Override
    public String toString() {
        return "ItemCardVO{id=" + id + ", title='" + title + "', coverUrl='" + coverUrl
                + "', price=" + price + ", tradeMode='" + tradeMode + "', campus='" + campus
                + "', conditionLevel='" + conditionLevel + "', viewCount=" + viewCount + ", categoryName=" + categoryName + "}";
    }
}
