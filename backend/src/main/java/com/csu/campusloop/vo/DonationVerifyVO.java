package com.csu.campusloop.vo;

import java.time.LocalDateTime;

public class DonationVerifyVO {

    private String certificateNo;
    private String itemTitle;
    private String clubName;
    private String donorMasked;
    private LocalDateTime auditTime;
    private boolean valid;

    public DonationVerifyVO(String certificateNo, String itemTitle, String clubName,
                            String donorMasked, LocalDateTime auditTime, boolean valid) {
        this.certificateNo = certificateNo;
        this.itemTitle = itemTitle;
        this.clubName = clubName;
        this.donorMasked = donorMasked;
        this.auditTime = auditTime;
        this.valid = valid;
    }

    public String getCertificateNo() { return certificateNo; }
    public void setCertificateNo(String certificateNo) { this.certificateNo = certificateNo; }

    public String getItemTitle() { return itemTitle; }
    public void setItemTitle(String itemTitle) { this.itemTitle = itemTitle; }

    public String getClubName() { return clubName; }
    public void setClubName(String clubName) { this.clubName = clubName; }

    public String getDonorMasked() { return donorMasked; }
    public void setDonorMasked(String donorMasked) { this.donorMasked = donorMasked; }

    public LocalDateTime getAuditTime() { return auditTime; }
    public void setAuditTime(LocalDateTime auditTime) { this.auditTime = auditTime; }

    public boolean isValid() { return valid; }
    public void setValid(boolean valid) { this.valid = valid; }

    @Override
    public String toString() {
        return "DonationVerifyVO{valid=" + valid
                + '}';
    }
}
