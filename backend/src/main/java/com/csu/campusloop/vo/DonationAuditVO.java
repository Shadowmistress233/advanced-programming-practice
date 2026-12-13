package com.csu.campusloop.vo;

public class DonationAuditVO {

    private Integer donationId;
    private Integer auditStatus;
    private String certificateNo;

    public DonationAuditVO(Integer donationId, Integer auditStatus, String certificateNo) {
        this.donationId = donationId;
        this.auditStatus = auditStatus;
        this.certificateNo = certificateNo;
    }

    public Integer getDonationId() { return donationId; }
    public void setDonationId(Integer donationId) { this.donationId = donationId; }

    public Integer getAuditStatus() { return auditStatus; }
    public void setAuditStatus(Integer auditStatus) { this.auditStatus = auditStatus; }

    public String getCertificateNo() { return certificateNo; }
    public void setCertificateNo(String certificateNo) { this.certificateNo = certificateNo; }

    @Override
    public String toString() {
        return "DonationAuditVO{donationId=" + donationId
                + ", auditStatus=" + auditStatus
                + '}';
    }
}
