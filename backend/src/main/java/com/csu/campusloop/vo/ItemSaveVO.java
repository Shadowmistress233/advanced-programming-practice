package com.csu.campusloop.vo;

/**
 * 物品发布/编辑返回出参。
 */
public class ItemSaveVO {

    private Integer itemId;
    private Integer status;

    public ItemSaveVO() {
    }

    public ItemSaveVO(Integer itemId, Integer status) {
        this.itemId = itemId;
        this.status = status;
    }

    public Integer getItemId() { return itemId; }
    public void setItemId(Integer itemId) { this.itemId = itemId; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}
