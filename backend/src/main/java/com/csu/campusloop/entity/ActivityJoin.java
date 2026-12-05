package com.csu.campusloop.entity;

import java.time.LocalDateTime;

/**
 * 活动报名实体（对应表 activity_join）。
 */
public class ActivityJoin {
    private Integer id;
    private Integer activityId;
    private Integer userId;
    private String joinNo;
    private Integer status;
    private LocalDateTime createTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getActivityId() { return activityId; }
    public void setActivityId(Integer activityId) { this.activityId = activityId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getJoinNo() { return joinNo; }
    public void setJoinNo(String joinNo) { this.joinNo = joinNo; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    @Override
    public String toString() {
        return "ActivityJoin{id=" + id + ", activityId=" + activityId + ", userId=" + userId
                + ", joinNo='" + joinNo + "', status=" + status + "}";
    }
}
