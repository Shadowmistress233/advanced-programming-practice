package com.csu.campusloop.vo;

import com.csu.campusloop.entity.OperLog;
import java.time.LocalDateTime;

public class OperLogVO {
    private final Integer logId;
    private final String userName;
    private final String role;
    private final String operType;
    private final String operDesc;
    private final LocalDateTime operTime;
    private final String ipAddress;

    public OperLogVO(OperLog log) {
        logId = log.getId();
        userName = log.getUserName();
        role = log.getRole();
        operType = log.getOperType();
        operDesc = log.getOperDesc();
        operTime = log.getOperTime();
        ipAddress = log.getIpAddress();
    }

    public Integer getLogId() { return logId; }
    public String getUserName() { return userName; }
    public String getRole() { return role; }
    public String getOperType() { return operType; }
    public String getOperDesc() { return operDesc; }
    public LocalDateTime getOperTime() { return operTime; }
    public String getIpAddress() { return ipAddress; }
}
