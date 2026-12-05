package com.csu.campusloop.entity;

import java.time.LocalDateTime;

/**
 * 操作日志实体（对应表 oper_log）。
 */
public class OperLog {
    private Integer id;
    private Integer userId;
    private String userName;
    private String role;
    private String operType;
    private String operDesc;
    private LocalDateTime operTime;
    private String ipAddress;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getOperType() { return operType; }
    public void setOperType(String operType) { this.operType = operType; }
    public String getOperDesc() { return operDesc; }
    public void setOperDesc(String operDesc) { this.operDesc = operDesc; }
    public LocalDateTime getOperTime() { return operTime; }
    public void setOperTime(LocalDateTime operTime) { this.operTime = operTime; }
    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

    @Override
    public String toString() {
        return "OperLog{id=" + id + ", userId=" + userId + ", userName='" + userName
                + "', operType='" + operType + "', ipAddress='" + ipAddress + "'}";
    }
}
