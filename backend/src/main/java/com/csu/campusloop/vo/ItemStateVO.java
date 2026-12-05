package com.csu.campusloop.vo;

/**
 * 物品状态变更返回出参。
 */
public class ItemStateVO {

    private Integer itemId;
    private Integer status;

    public ItemStateVO() {
    }

    public ItemStateVO(Integer itemId, Integer status) {
        this.itemId = itemId;
        this.status = status;
    }

    public Integer getItemId() { return itemId; }
    public void setItemId(Integer itemId) { this.itemId = itemId; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}
