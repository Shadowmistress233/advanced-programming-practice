package com.csu.campusloop.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 物品详情完整出参（GET /api/items/{id}）。
 */
public class ItemDetailVO {

    private Integer id;
    private Integer ownerId;
    private String ownerName;
    private String ownerCollege;
    private Integer ownerCreditScore;
    private String ownerCreditLevel;
    private Boolean owner;
    private String title;
    private Integer categoryId;
    private String categoryName;
    private String conditionLevel;
    private String tradeMode;
    private String expectItem;
    private BigDecimal price;
    private String campus;
    private String tradePlace;
    private String description;
    private String coverUrl;
    private List<String> images;
    private Integer status;
    private Integer viewCount;
    private LocalDateTime createTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getOwnerId() { return ownerId; }
    public void setOwnerId(Integer ownerId) { this.ownerId = ownerId; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public String getOwnerCollege() { return ownerCollege; }
    public void setOwnerCollege(String ownerCollege) { this.ownerCollege = ownerCollege; }
    public Integer getOwnerCreditScore() { return ownerCreditScore; }
    public void setOwnerCreditScore(Integer ownerCreditScore) { this.ownerCreditScore = ownerCreditScore; }
    public String getOwnerCreditLevel() { return ownerCreditLevel; }
    public void setOwnerCreditLevel(String ownerCreditLevel) { this.ownerCreditLevel = ownerCreditLevel; }
    public Boolean getOwner() { return owner; }
    public void setOwner(Boolean owner) { this.owner = owner; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public String getConditionLevel() { return conditionLevel; }
    public void setConditionLevel(String conditionLevel) { this.conditionLevel = conditionLevel; }
    public String getTradeMode() { return tradeMode; }
    public void setTradeMode(String tradeMode) { this.tradeMode = tradeMode; }
    public String getExpectItem() { return expectItem; }
    public void setExpectItem(String expectItem) { this.expectItem = expectItem; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getCampus() { return campus; }
    public void setCampus(String campus) { this.campus = campus; }
    public String getTradePlace() { return tradePlace; }
    public void setTradePlace(String tradePlace) { this.tradePlace = tradePlace; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
    public List<String> getImages() { return images; }
    public void setImages(List<String> images) { this.images = images; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Integer getViewCount() { return viewCount; }
    public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
