package com.csu.campusloop.entity;

import java.time.LocalDateTime;

/**
 * 捐赠记录实体（对应表 donation）。
 */
public class Donation {
    private Integer id;
    private Integer itemId;
    private Integer donorId;
    private Integer clubId;
    private Integer auditStatus;
    private String auditUser;
    private LocalDateTime auditTime;
    private String auditRemark;
    private String certificateNo;
    private LocalDateTime createTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getItemId() { return itemId; }
    public void setItemId(Integer itemId) { this.itemId = itemId; }
    public Integer getDonorId() { return donorId; }
    public void setDonorId(Integer donorId) { this.donorId = donorId; }
    public Integer getClubId() { return clubId; }
    public void setClubId(Integer clubId) { this.clubId = clubId; }
    public Integer getAuditStatus() { return auditStatus; }
    public void setAuditStatus(Integer auditStatus) { this.auditStatus = auditStatus; }
    public String getAuditUser() { return auditUser; }
    public void setAuditUser(String auditUser) { this.auditUser = auditUser; }
    public LocalDateTime getAuditTime() { return auditTime; }
    public void setAuditTime(LocalDateTime auditTime) { this.auditTime = auditTime; }
    public String getAuditRemark() { return auditRemark; }
    public void setAuditRemark(String auditRemark) { this.auditRemark = auditRemark; }
    public String getCertificateNo() { return certificateNo; }
    public void setCertificateNo(String certificateNo) { this.certificateNo = certificateNo; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    @Override
    public String toString() {
        return "Donation{id=" + id + ", itemId=" + itemId + ", donorId=" + donorId
                + ", clubId=" + clubId + ", auditStatus=" + auditStatus + ", certificateNo='" + certificateNo + "'}";
    }
}
