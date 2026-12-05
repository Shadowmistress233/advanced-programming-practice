package com.csu.campusloop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 取消流转单入参（POST /api/orders/{id}/cancel）。
 *
 * <p>{@code id} 由 Controller 从路径参数注入；{@code closeReason} 为空直接返回 1001，
 * 保证详情页与后台审计能看到取消理由。
 */
public class ExchangeOrderCancelDTO {

    /** 路径参数：流转单 ID。 */
    private Integer id;

    /** 取消原因（必填，≤ 255 字）。 */
    @NotBlank(message = "取消原因不能为空")
    @Size(max = 255, message = "取消原因不能超过 255 字")
    private String closeReason;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCloseReason() {
        return closeReason;
    }

    public void setCloseReason(String closeReason) {
        this.closeReason = closeReason;
    }
}