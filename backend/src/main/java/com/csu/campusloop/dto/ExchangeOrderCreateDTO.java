package com.csu.campusloop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 发起流转单入参（POST /api/orders）。
 *
 * <p>{@code offerItemId} 为交换模式的条件必填项，按 {@code tradeMode} 在 Service 内判定，
 * 不在 Bean Validation 里写死，避免寄售模式被误判为参数缺失。
 */
public class ExchangeOrderCreateDTO {

    /** 目标在售物品 ID（非本人发布）。 */
    @NotNull(message = "请选择目标物品")
    private Integer itemId;

    /** 流转方式：exchange 以物易物 / consign 低价寄售，须与目标物品一致。 */
    @NotBlank(message = "请选择流转方式")
    @Pattern(regexp = "exchange|consign", message = "流转方式仅支持 exchange 或 consign")
    private String tradeMode;

    /** 交换模式必填：发起人名下在售物品 ID。 */
    private Integer offerItemId;

    /** 留言，≤ 200 字（随站内通知下发）。 */
    @Size(max = 200, message = "留言不能超过 200 字")
    private String message;

    public Integer getItemId() {
        return itemId;
    }

    public void setItemId(Integer itemId) {
        this.itemId = itemId;
    }

    public String getTradeMode() {
        return tradeMode;
    }

    public void setTradeMode(String tradeMode) {
        this.tradeMode = tradeMode;
    }

    public Integer getOfferItemId() {
        return offerItemId;
    }

    public void setOfferItemId(Integer offerItemId) {
        this.offerItemId = offerItemId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}