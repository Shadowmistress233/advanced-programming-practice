package com.csu.campusloop.entity;

/**
 * 物品分类实体（对应表 category）。
 */
public class Category {
    private Integer id;
    private String categoryName;
    private Integer parentId;
    private Integer sortNo;
    private Integer isShow;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public Integer getParentId() { return parentId; }
    public void setParentId(Integer parentId) { this.parentId = parentId; }
    public Integer getSortNo() { return sortNo; }
    public void setSortNo(Integer sortNo) { this.sortNo = sortNo; }
    public Integer getIsShow() { return isShow; }
    public void setIsShow(Integer isShow) { this.isShow = isShow; }

    @Override
    public String toString() {
        return "Category{id=" + id + ", categoryName='" + categoryName
                + "', parentId=" + parentId + ", sortNo=" + sortNo + ", isShow=" + isShow + "}";
    }
}
