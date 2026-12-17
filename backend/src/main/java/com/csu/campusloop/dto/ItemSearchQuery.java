package com.csu.campusloop.dto;

import java.math.BigDecimal;

/** 物品检索的筛选与排序参数。 */
public class ItemSearchQuery extends PageQuery {

    /** 可搜索物品标题、描述或分类名称。 */
    private String keyword;
    private Integer categoryId;
    private String conditionLevel;
    private String campus;
    private String tradeMode;
    // 价格上下限可以只填一边，页码和每页条数从 PageQuery 继承。
    private BigDecimal minPrice;
    private BigDecimal maxPrice;

    /** 可传 latest、hot、price_asc 或 price_desc，默认按最新发布排序。 */
    private String sort;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getConditionLevel() {
        return conditionLevel;
    }

    public void setConditionLevel(String conditionLevel) {
        this.conditionLevel = conditionLevel;
    }

    public String getCampus() {
        return campus;
    }

    public void setCampus(String campus) {
        this.campus = campus;
    }

    public String getTradeMode() {
        return tradeMode;
    }

    public void setTradeMode(String tradeMode) {
        this.tradeMode = tradeMode;
    }

    public BigDecimal getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }

    public String getSort() {
        return sort;
    }

    public void setSort(String sort) {
        this.sort = sort;
    }

    @Override
    public String toString() {
        return "ItemSearchQuery{keyword='" + keyword + "', categoryId=" + categoryId
                + ", conditionLevel='" + conditionLevel + "', campus='" + campus
                + "', tradeMode='" + tradeMode + "', minPrice=" + minPrice + ", maxPrice=" + maxPrice
                + ", sort='" + sort + "', page=" + getPage() + ", pageSize=" + getPageSize() + "}";
    }
}
