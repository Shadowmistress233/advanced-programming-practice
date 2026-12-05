package com.csu.campusloop.entity;

import java.time.LocalDateTime;

/**
 * 举报表实体（兼积分申诉工单，对应表 report）。
 */
public class Report {
    private Integer id;
    private Integer itemId;
    private Integer reporterId;
    private String reportType;
    private String reportContent;
    private Integer handleStatus;
    private String handleUser;
    private LocalDateTime handleTime;
    private LocalDateTime createTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getItemId() { return itemId; }
    public void setItemId(Integer itemId) { this.itemId = itemId; }
    public Integer getReporterId() { return reporterId; }
    public void setReporterId(Integer reporterId) { this.reporterId = reporterId; }
    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType = reportType; }
    public String getReportContent() { return reportContent; }
    public void setReportContent(String reportContent) { this.reportContent = reportContent; }
    public Integer getHandleStatus() { return handleStatus; }
    public void setHandleStatus(Integer handleStatus) { this.handleStatus = handleStatus; }
    public String getHandleUser() { return handleUser; }
    public void setHandleUser(String handleUser) { this.handleUser = handleUser; }
    public LocalDateTime getHandleTime() { return handleTime; }
    public void setHandleTime(LocalDateTime handleTime) { this.handleTime = handleTime; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    @Override
    public String toString() {
        return "Report{id=" + id + ", itemId=" + itemId + ", reporterId=" + reporterId
                + ", reportType='" + reportType + "', handleStatus=" + handleStatus + "}";
    }
}
