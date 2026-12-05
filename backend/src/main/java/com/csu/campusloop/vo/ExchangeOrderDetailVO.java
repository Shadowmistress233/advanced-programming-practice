package com.csu.campusloop.vo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 流转单详情出参（GET /api/orders/{id}），仅参与双方可见。
 *
 * <p>安全红线：出参不含 {@code verify_code}，核销码只经模块 05 的二维码通道下发。
 * {@code allowedActions} 由服务端按“当前身份 + 状态机”计算，前端只做渲染，不自行推断可执行动作。
 */
public class ExchangeOrderDetailVO {

    private Integer orderId;
    private String orderNo;
    private String tradeMode;
    private String tradeModeText;
    private Integer orderStatus;
    private String orderStatusText;

    private Integer fromUserId;
    private Integer toUserId;
    private String fromUserName;
    private String toUserName;
    /** 当前登录用户在该单据中的角色：from 我发起 / to 我收到。 */
    private String roleType;

    private ExchangeOrderItemVO item;
    private ExchangeOrderItemVO offerItem;

    private LocalDateTime confirmTime;
    private LocalDateTime appointTime;
    private String appointPlace;
    private LocalDateTime finishTime;
    private LocalDateTime createTime;
    private String closeReason;

    /**
     * 当前身份可执行的动作白名单（服务端按“身份 + 状态机”计算）：
     * 本模块产出 confirm / cancel；appoint / verify 由模块 05 接入后追加，review 由模块 07 接入后追加。
     */
    private List<String> allowedActions = new ArrayList<>();
    /** 状态步骤条（含当前进度标记）。 */
    private List<Step> steps = new ArrayList<>();

    /**
     * 状态步骤条节点。
     */
    public static class Step {
        private Integer code;
        private String label;
        /** done（已完成）/ current（当前）/ todo（未到达）/ skipped（已取消或违约）。 */
        private String state;

        public Step() {
        }

        public Step(Integer code, String label, String state) {
            this.code = code;
            this.label = label;
            this.state = state;
        }

        public Integer getCode() {
            return code;
        }

        public void setCode(Integer code) {
            this.code = code;
        }

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public String getState() {
            return state;
        }

        public void setState(String state) {
            this.state = state;
        }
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

    public Integer getFromUserId() {
        return fromUserId;
    }

    public void setFromUserId(Integer fromUserId) {
        this.fromUserId = fromUserId;
    }

    public Integer getToUserId() {
        return toUserId;
    }

    public void setToUserId(Integer toUserId) {
        this.toUserId = toUserId;
    }

    public String getFromUserName() {
        return fromUserName;
    }

    public void setFromUserName(String fromUserName) {
        this.fromUserName = fromUserName;
    }

    public String getToUserName() {
        return toUserName;
    }

    public void setToUserName(String toUserName) {
        this.toUserName = toUserName;
    }

    public String getRoleType() {
        return roleType;
    }

    public void setRoleType(String roleType) {
        this.roleType = roleType;
    }

    public ExchangeOrderItemVO getItem() {
        return item;
    }

    public void setItem(ExchangeOrderItemVO item) {
        this.item = item;
    }

    public ExchangeOrderItemVO getOfferItem() {
        return offerItem;
    }

    public void setOfferItem(ExchangeOrderItemVO offerItem) {
        this.offerItem = offerItem;
    }

    public LocalDateTime getConfirmTime() {
        return confirmTime;
    }

    public void setConfirmTime(LocalDateTime confirmTime) {
        this.confirmTime = confirmTime;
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

    public List<String> getAllowedActions() {
        return allowedActions;
    }

    public void setAllowedActions(List<String> allowedActions) {
        this.allowedActions = allowedActions;
    }

    public List<Step> getSteps() {
        return steps;
    }

    public void setSteps(List<Step> steps) {
        this.steps = steps;
    }
}