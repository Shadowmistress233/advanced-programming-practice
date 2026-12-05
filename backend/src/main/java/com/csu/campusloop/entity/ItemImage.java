package com.csu.campusloop.entity;

import java.time.LocalDateTime;

/**
 * 物品图片实体（对应表 item_image）。
 */
public class ItemImage {
    private Integer id;
    private Integer itemId;
    private String imgUrl;
    private Integer sortNo;
    private LocalDateTime createTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getItemId() { return itemId; }
    public void setItemId(Integer itemId) { this.itemId = itemId; }
    public String getImgUrl() { return imgUrl; }
    public void setImgUrl(String imgUrl) { this.imgUrl = imgUrl; }
    public Integer getSortNo() { return sortNo; }
    public void setSortNo(Integer sortNo) { this.sortNo = sortNo; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    @Override
    public String toString() {
        return "ItemImage{id=" + id + ", itemId=" + itemId + ", imgUrl='" + imgUrl + "', sortNo=" + sortNo + "}";
    }
}
