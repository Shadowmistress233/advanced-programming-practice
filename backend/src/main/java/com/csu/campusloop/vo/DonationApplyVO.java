package com.csu.campusloop.vo;

public class DonationApplyVO {

    private Integer donationId;
    private Integer auditStatus;

    public DonationApplyVO(Integer donationId, Integer auditStatus) {
        this.donationId = donationId;
        this.auditStatus = auditStatus;
    }

    public Integer getDonationId() { return donationId; }
    public void setDonationId(Integer donationId) { this.donationId = donationId; }

    public Integer getAuditStatus() { return auditStatus; }
    public void setAuditStatus(Integer auditStatus) { this.auditStatus = auditStatus; }

    @Override
    public String toString() {
        return "DonationApplyVO{donationId=" + donationId
                + ", auditStatus=" + auditStatus
                + '}';
    }
}
