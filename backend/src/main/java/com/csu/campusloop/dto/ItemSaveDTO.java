package com.csu.campusloop.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

/**
 * 物品发布与编辑合一入参（POST /api/items）。
 */
public class ItemSaveDTO {

    /** 为空表示新发布，非空表示编辑已有物品 */
    private Integer itemId;

    @NotBlank(message = "物品标题不能为空")
    @Size(min = 4, max = 40, message = "物品标题长度须为 4～40 字")
    private String title;

    @NotNull(message = "请选择物品分类")
    private Integer categoryId;

    @NotBlank(message = "请选择物品成色")
    private String conditionLevel;

    @NotBlank(message = "请选择流转方式")
    private String tradeMode;

    @Size(max = 100, message = "期望交换物品不能超过 100 字")
    private String expectItem;

    @Digits(integer = 8, fraction = 2, message = "寄售价格最多保留两位小数")
    private BigDecimal price;

    @NotBlank(message = "请选择所在校区")
    private String campus;

    @Size(max = 50, message = "建议面交地点不能超过 50 字")
    private String tradePlace;

    @Size(max = 500, message = "物品描述不能超过 500 字")
    private String description;

    /** 编辑态保留的旧图路径列表 */
    private List<String> keepImageUrls;

    public Integer getItemId() { return itemId; }
    public void setItemId(Integer itemId) { this.itemId = itemId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }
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
    public List<String> getKeepImageUrls() { return keepImageUrls; }
    public void setKeepImageUrls(List<String> keepImageUrls) { this.keepImageUrls = keepImageUrls; }
}
