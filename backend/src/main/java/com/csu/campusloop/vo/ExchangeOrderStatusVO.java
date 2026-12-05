package com.csu.campusloop.vo;

import com.csu.campusloop.config.ExchangeOrderStatusEnum;

/**
 * 接单确认出参（POST /api/orders/{id}/confirm → orderId, orderStatus）。
 */
public class ExchangeOrderStatusVO {

    private Integer orderId;
    private Integer orderStatus;
    private String orderStatusText;

    public ExchangeOrderStatusVO() {
    }

    public ExchangeOrderStatusVO(Integer orderId, Integer orderStatus) {
        this.orderId = orderId;
        this.orderStatus = orderStatus;
        this.orderStatusText = ExchangeOrderStatusEnum.labelOf(orderStatus);
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public Integer getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
        this.orderStatusText = ExchangeOrderStatusEnum.labelOf(orderStatus);
    }

    public String getOrderStatusText() {
        return orderStatusText;
    }

    public void setOrderStatusText(String orderStatusText) {
        this.orderStatusText = orderStatusText;
    }
}