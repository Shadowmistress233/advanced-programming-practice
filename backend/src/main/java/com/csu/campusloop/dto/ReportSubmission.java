package com.csu.campusloop.dto;

import jakarta.validation.constraints.*;

public class ReportSubmission {
    @Positive
    private Integer itemId;

    @NotBlank
    private String reportType;

    @NotBlank @Size(max = 500)
    private String reportContent;

    public Integer getItemId() { return itemId; }
    public void setItemId(Integer itemId) { this.itemId = itemId; }

    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType = reportType; }

    public String getReportContent() { return reportContent; }
    public void setReportContent(String reportContent) { this.reportContent = reportContent; }
}
