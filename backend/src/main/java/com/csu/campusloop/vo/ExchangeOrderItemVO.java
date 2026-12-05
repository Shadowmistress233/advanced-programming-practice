package com.csu.campusloop.vo;

import java.math.BigDecimal;

/**
 * 流转单中的物品摘要（目标物品与换出物品共用）。
 */
public class ExchangeOrderItemVO {

    private Integer itemId;
    private String title;
    private String coverUrl;
    private String tradeMode;
    private String tradeModeText;
    private String expectItem;
    private BigDecimal price;
    private String campus;
    private String conditionLevel;
    private Integer ownerId;
    private String ownerName;
    private Integer status;

    public Integer getItemId() {
        return itemId;
    }

    public void setItemId(Integer itemId) {
        this.itemId = itemId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }

    public String getTradeMode() {
        return tradeMode;
    }

    public void setTradeMode(String tradeMode) {
        this.tradeMode = tradeMode;
    }

    public String getTradeModeText() {
        return tradeModeText;
    }

    public void setTradeModeText(String tradeModeText) {
        this.tradeModeText = tradeModeText;
    }

    public String getExpectItem() {
        return expectItem;
    }

    public void setExpectItem(String expectItem) {
        this.expectItem = expectItem;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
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

    public Integer getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Integer ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}