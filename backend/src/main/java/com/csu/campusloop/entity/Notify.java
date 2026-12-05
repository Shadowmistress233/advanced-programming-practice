package com.csu.campusloop.entity;

import java.time.LocalDateTime;

/**
 * 站内通知实体（对应表 notify）。
 */
public class Notify {
    private Integer id;
    private Integer userId;
    private String title;
    private String content;
    private String notifyType;
    private Integer isRead;
    private LocalDateTime createTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getNotifyType() { return notifyType; }
    public void setNotifyType(String notifyType) { this.notifyType = notifyType; }
    public Integer getIsRead() { return isRead; }
    public void setIsRead(Integer isRead) { this.isRead = isRead; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    @Override
    public String toString() {
        return "Notify{id=" + id + ", userId=" + userId + ", title='" + title
                + "', notifyType='" + notifyType + "', isRead=" + isRead + "}";
    }
}
