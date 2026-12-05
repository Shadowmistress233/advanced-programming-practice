package com.csu.campusloop.vo;

import java.util.List;

/**
 * 发起流转单出参（POST /api/orders → orderId, orderNo, orderStatus, lockedItems[]）。
 */
public class ExchangeOrderCreateVO {

    private Integer orderId;
    private String orderNo;
    private Integer orderStatus;
    private List<Integer> lockedItems;

    public ExchangeOrderCreateVO() {
    }

    public ExchangeOrderCreateVO(Integer orderId, String orderNo, Integer orderStatus, List<Integer> lockedItems) {
        this.orderId = orderId;
        this.orderNo = orderNo;
        this.orderStatus = orderStatus;
        this.lockedItems = lockedItems;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public Integer getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
    }

    public List<Integer> getLockedItems() {
        return lockedItems;
    }

    public void setLockedItems(List<Integer> lockedItems) {
        this.lockedItems = lockedItems;
    }
}