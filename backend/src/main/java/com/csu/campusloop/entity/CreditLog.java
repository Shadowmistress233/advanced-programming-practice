package com.csu.campusloop.entity;

import java.time.LocalDateTime;

/**
 * 诚信积分流水实体（对应表 credit_log）。
 */
public class CreditLog {
    private Integer id;
    private Integer userId;
    private Integer changeValue;
    private String reasonType;
    private Integer refId;
    private String remark;
    private LocalDateTime createTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public Integer getChangeValue() { return changeValue; }
    public void setChangeValue(Integer changeValue) { this.changeValue = changeValue; }
    public String getReasonType() { return reasonType; }
    public void setReasonType(String reasonType) { this.reasonType = reasonType; }
    public Integer getRefId() { return refId; }
    public void setRefId(Integer refId) { this.refId = refId; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    @Override
    public String toString() {
        return "CreditLog{id=" + id + ", userId=" + userId + ", changeValue=" + changeValue
                + ", reasonType='" + reasonType + "', refId=" + refId + "}";
    }
}
