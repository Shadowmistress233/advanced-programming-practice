package com.csu.campusloop.dto;

import jakarta.validation.constraints.*;

public class ReportDecision {
    @NotNull @Min(1) @Max(2)
    private Integer handleStatus;

    @NotBlank @Size(max = 30)
    private String action;

    @Size(max = 255)
    private String remark;

    public Integer getHandleStatus() { return handleStatus; }
    public void setHandleStatus(Integer handleStatus) { this.handleStatus = handleStatus; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
