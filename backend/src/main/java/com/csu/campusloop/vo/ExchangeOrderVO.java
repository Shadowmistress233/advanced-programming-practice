package com.csu.campusloop.vo;

import java.time.LocalDateTime;

/**
 * 我的流转列表项（GET /api/orders/mine 的 PageInfo&lt;OrderVO&gt; 元素）。
 *
 * <p>只承载列表展示必需字段，不含 {@code verify_code} 等敏感字段。
 */
public class ExchangeOrderVO {

    private Integer orderId;
    private String orderNo;
    private String tradeMode;
    private String tradeModeText;
    private Integer orderStatus;
    private String orderStatusText;
    /** 当前登录用户在该单据中的角色：from 我发起 / to 我收到。 */
    private String roleType;

    private Integer itemId;
    private String itemTitle;
    private String itemCoverUrl;
    private Integer offerItemId;
    private String offerItemTitle;
    private String offerItemCoverUrl;

    /** 对方账号昵称（发起方视角为物品所有者，所有者视角为发起人）。 */
    private Integer peerId;
    private String peerName;

    private LocalDateTime appointTime;
    private String appointPlace;
    private LocalDateTime finishTime;
    private LocalDateTime createTime;
    private String closeReason;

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

    public Integer getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
    }

    public String getOrderStatusText() {
        return orderStatusText;
    }

    public void setOrderStatusText(String orderStatusText) {
        this.orderStatusText = orderStatusText;
    }

    public String getRoleType() {
        return roleType;
    }

    public void setRoleType(String roleType) {
        this.roleType = roleType;
    }

    public Integer getItemId() {
        return itemId;
    }

    public void setItemId(Integer itemId) {
        this.itemId = itemId;
    }

    public String getItemTitle() {
        return itemTitle;
    }

    public void setItemTitle(String itemTitle) {
        this.itemTitle = itemTitle;
    }

    public String getItemCoverUrl() {
        return itemCoverUrl;
    }

    public void setItemCoverUrl(String itemCoverUrl) {
        this.itemCoverUrl = itemCoverUrl;
    }

    public Integer getOfferItemId() {
        return offerItemId;
    }

    public void setOfferItemId(Integer offerItemId) {
        this.offerItemId = offerItemId;
    }

    public String getOfferItemTitle() {
        return offerItemTitle;
    }

    public void setOfferItemTitle(String offerItemTitle) {
        this.offerItemTitle = offerItemTitle;
    }

    public String getOfferItemCoverUrl() {
        return offerItemCoverUrl;
    }

    public void setOfferItemCoverUrl(String offerItemCoverUrl) {
        this.offerItemCoverUrl = offerItemCoverUrl;
    }

    public Integer getPeerId() {
        return peerId;
    }

    public void setPeerId(Integer peerId) {
        this.peerId = peerId;
    }

    public String getPeerName() {
        return peerName;
    }

    public void setPeerName(String peerName) {
        this.peerName = peerName;
    }

    public LocalDateTime getAppointTime() {
        return appointTime;
    }

    public void setAppointTime(LocalDateTime appointTime) {
        this.appointTime = appointTime;
    }

    public String getAppointPlace() {
        return appointPlace;
    }

    public void setAppointPlace(String appointPlace) {
        this.appointPlace = appointPlace;
    }

    public LocalDateTime getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(LocalDateTime finishTime) {
        this.finishTime = finishTime;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public String getCloseReason() {
        return closeReason;
    }

    public void setCloseReason(String closeReason) {
        this.closeReason = closeReason;
    }
}