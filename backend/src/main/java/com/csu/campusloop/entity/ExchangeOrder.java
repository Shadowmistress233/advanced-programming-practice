package com.csu.campusloop.entity;

import java.time.LocalDateTime;

/**
 * 流转单实体（对应表 exchange_order）。
 */
public class ExchangeOrder {
    private Integer id;
    private String orderNo;
    private Integer itemId;
    private Integer fromUserId;
    private Integer toUserId;
    private String tradeMode;
    private Integer offerItemId;
    private Integer orderStatus;
    private LocalDateTime confirmTime;
    private LocalDateTime appointTime;
    private String appointPlace;
    private String verifyCode;
    private LocalDateTime finishTime;
    private String closeReason;
    private LocalDateTime createTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public Integer getItemId() { return itemId; }
    public void setItemId(Integer itemId) { this.itemId = itemId; }
    public Integer getFromUserId() { return fromUserId; }
    public void setFromUserId(Integer fromUserId) { this.fromUserId = fromUserId; }
    public Integer getToUserId() { return toUserId; }
    public void setToUserId(Integer toUserId) { this.toUserId = toUserId; }
    public String getTradeMode() { return tradeMode; }
    public void setTradeMode(String tradeMode) { this.tradeMode = tradeMode; }
    public Integer getOfferItemId() { return offerItemId; }
    public void setOfferItemId(Integer offerItemId) { this.offerItemId = offerItemId; }
    public Integer getOrderStatus() { return orderStatus; }
    public void setOrderStatus(Integer orderStatus) { this.orderStatus = orderStatus; }
    public LocalDateTime getConfirmTime() { return confirmTime; }
    public void setConfirmTime(LocalDateTime confirmTime) { this.confirmTime = confirmTime; }
    public LocalDateTime getAppointTime() { return appointTime; }
    public void setAppointTime(LocalDateTime appointTime) { this.appointTime = appointTime; }
    public String getAppointPlace() { return appointPlace; }
    public void setAppointPlace(String appointPlace) { this.appointPlace = appointPlace; }
    public String getVerifyCode() { return verifyCode; }
    public void setVerifyCode(String verifyCode) { this.verifyCode = verifyCode; }
    public LocalDateTime getFinishTime() { return finishTime; }
    public void setFinishTime(LocalDateTime finishTime) { this.finishTime = finishTime; }
    public String getCloseReason() { return closeReason; }
    public void setCloseReason(String closeReason) { this.closeReason = closeReason; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    @Override
    public String toString() {
        return "ExchangeOrder{id=" + id + ", orderNo='" + orderNo + "', itemId=" + itemId
                + ", tradeMode='" + tradeMode + "', orderStatus=" + orderStatus + "}";
    }
}
