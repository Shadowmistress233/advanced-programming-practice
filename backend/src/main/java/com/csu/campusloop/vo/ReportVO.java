package com.csu.campusloop.vo;

import com.csu.campusloop.entity.Report;
import java.time.LocalDateTime;

public record ReportVO(Integer reportId, Integer itemId, Integer reporterId, String reportType,
                       String reportContent, Integer handleStatus, String handleUser,
                       LocalDateTime handleTime, LocalDateTime createTime) {
    public static ReportVO from(Report report) {
        return new ReportVO(report.getId(), report.getItemId(), report.getReporterId(),
                report.getReportType(), report.getReportContent(), report.getHandleStatus(),
                report.getHandleUser(), report.getHandleTime(), report.getCreateTime());
    }
}
