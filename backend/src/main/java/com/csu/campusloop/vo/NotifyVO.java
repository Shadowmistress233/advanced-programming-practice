package com.csu.campusloop.vo;

import com.csu.campusloop.entity.Notify;
import java.time.LocalDateTime;

/** 消息列表的公开字段，接收人由当前会话确定。 */
public class NotifyVO {
    private final Integer id;
    private final String title;
    private final String content;
    private final String notifyType;
    private final Integer isRead;
    private final LocalDateTime createTime;

    public NotifyVO(Notify notify) {
        id = notify.getId();
        title = notify.getTitle();
        content = notify.getContent();
        notifyType = notify.getNotifyType();
        isRead = notify.getIsRead();
        createTime = notify.getCreateTime();
    }

    public Integer getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getNotifyType() { return notifyType; }
    public Integer getIsRead() { return isRead; }
    public LocalDateTime getCreateTime() { return createTime; }
}
