package com.csu.campusloop.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 统计日表实体（对应表 stat_daily）。
 */
public class StatDaily {
    private Integer id;
    private LocalDate statDate;
    private String campus;
    private Integer publishCount;
    private Integer viewCount;
    private Integer orderCount;
    private Integer finishCount;
    private Integer exchangeCount;
    private Integer consignCount;
    private Integer donationCount;
    private Integer defaultCount;
    private Integer activeUserCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public LocalDate getStatDate() { return statDate; }
    public void setStatDate(LocalDate statDate) { this.statDate = statDate; }
    public String getCampus() { return campus; }
    public void setCampus(String campus) { this.campus = campus; }
    public Integer getPublishCount() { return publishCount; }
    public void setPublishCount(Integer publishCount) { this.publishCount = publishCount; }
    public Integer getViewCount() { return viewCount; }
    public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }
    public Integer getOrderCount() { return orderCount; }
    public void setOrderCount(Integer orderCount) { this.orderCount = orderCount; }
    public Integer getFinishCount() { return finishCount; }
    public void setFinishCount(Integer finishCount) { this.finishCount = finishCount; }
    public Integer getExchangeCount() { return exchangeCount; }
    public void setExchangeCount(Integer exchangeCount) { this.exchangeCount = exchangeCount; }
    public Integer getConsignCount() { return consignCount; }
    public void setConsignCount(Integer consignCount) { this.consignCount = consignCount; }
    public Integer getDonationCount() { return donationCount; }
    public void setDonationCount(Integer donationCount) { this.donationCount = donationCount; }
    public Integer getDefaultCount() { return defaultCount; }
    public void setDefaultCount(Integer defaultCount) { this.defaultCount = defaultCount; }
    public Integer getActiveUserCount() { return activeUserCount; }
    public void setActiveUserCount(Integer activeUserCount) { this.activeUserCount = activeUserCount; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    @Override
    public String toString() {
        return "StatDaily{id=" + id + ", statDate=" + statDate + ", campus='" + campus
                + "', publishCount=" + publishCount + ", finishCount=" + finishCount + "}";
    }
}
