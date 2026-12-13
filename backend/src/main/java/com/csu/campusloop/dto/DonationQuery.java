package com.csu.campusloop.dto;

public class DonationQuery extends PageQuery {

    private Integer auditStatus;
    private Integer clubId;

    public Integer getAuditStatus() { return auditStatus; }
    public void setAuditStatus(Integer auditStatus) { this.auditStatus = auditStatus; }

    public Integer getClubId() { return clubId; }
    public void setClubId(Integer clubId) { this.clubId = clubId; }

    @Override
    public String toString() {
        return "DonationQuery{auditStatus=" + auditStatus
                + ", clubId=" + clubId
                + '}';
    }
}
