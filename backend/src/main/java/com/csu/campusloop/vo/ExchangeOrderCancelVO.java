package com.csu.campusloop.vo;

import com.csu.campusloop.config.ExchangeOrderStatusEnum;
import java.util.List;

/**
 * 取消流转单出参（POST /api/orders/{id}/cancel → orderId, orderStatus, unlockedItems[]）。
 */
public class ExchangeOrderCancelVO {

    private Integer orderId;
    private Integer orderStatus;
    private String orderStatusText;
    private List<Integer> unlockedItems;

    public ExchangeOrderCancelVO() {
    }

    public ExchangeOrderCancelVO(Integer orderId, Integer orderStatus, List<Integer> unlockedItems) {
        this.orderId = orderId;
        this.orderStatus = orderStatus;
        this.orderStatusText = ExchangeOrderStatusEnum.labelOf(orderStatus);
        this.unlockedItems = unlockedItems;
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

    public List<Integer> getUnlockedItems() {
        return unlockedItems;
    }

    public void setUnlockedItems(List<Integer> unlockedItems) {
        this.unlockedItems = unlockedItems;
    }
}