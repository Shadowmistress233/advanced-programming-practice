package com.csu.campusloop.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DonationAuditDTO {

    @NotNull
    private Boolean pass;
    @Size(max = 255)
    private String auditRemark;

    public Boolean getPass() { return pass; }
    public void setPass(Boolean pass) { this.pass = pass; }

    public String getAuditRemark() { return auditRemark; }
    public void setAuditRemark(String auditRemark) { this.auditRemark = auditRemark; }

    @Override
    public String toString() {
        return "DonationAuditDTO{pass=" + pass
                + '}';
    }
}
