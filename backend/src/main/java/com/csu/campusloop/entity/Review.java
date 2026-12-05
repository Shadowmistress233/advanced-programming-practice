package com.csu.campusloop.entity;

import java.time.LocalDateTime;

/**
 * 履约评价实体（对应表 review）。
 */
public class Review {
    private Integer id;
    private Integer orderId;
    private Integer fromUserId;
    private Integer toUserId;
    private Integer score;
    private String content;
    private String tags;
    private LocalDateTime createTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }
    public Integer getFromUserId() { return fromUserId; }
    public void setFromUserId(Integer fromUserId) { this.fromUserId = fromUserId; }
    public Integer getToUserId() { return toUserId; }
    public void setToUserId(Integer toUserId) { this.toUserId = toUserId; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    @Override
    public String toString() {
        return "Review{id=" + id + ", orderId=" + orderId + ", fromUserId=" + fromUserId
                + ", toUserId=" + toUserId + ", score=" + score + "}";
    }
}
