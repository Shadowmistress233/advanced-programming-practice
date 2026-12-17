package com.csu.campusloop.vo;

import com.csu.campusloop.entity.StatDaily;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** 页面和 Excel 共用的一份统计结果。占比和违约率的单位都是百分数。 */
public class DashboardVO {
    private String campus;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<StatDaily> trend;
    private Map<String, Long> totals;
    private BigDecimal defaultRate;
    private Map<String, BigDecimal> categoryShare;
    private Map<String, BigDecimal> tradeModeShare;
    private Map<String, Long> funnel;

    public String getCampus() { return campus; }
    public void setCampus(String campus) { this.campus = campus; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public List<StatDaily> getTrend() { return trend; }
    public void setTrend(List<StatDaily> trend) { this.trend = trend; }
    public Map<String, Long> getTotals() { return totals; }
    public void setTotals(Map<String, Long> totals) { this.totals = totals; }
    public BigDecimal getDefaultRate() { return defaultRate; }
    public void setDefaultRate(BigDecimal defaultRate) { this.defaultRate = defaultRate; }
    public Map<String, BigDecimal> getCategoryShare() { return categoryShare; }
    public void setCategoryShare(Map<String, BigDecimal> categoryShare) { this.categoryShare = categoryShare; }
    public Map<String, BigDecimal> getTradeModeShare() { return tradeModeShare; }
    public void setTradeModeShare(Map<String, BigDecimal> tradeModeShare) { this.tradeModeShare = tradeModeShare; }
    public Map<String, Long> getFunnel() { return funnel; }
    public void setFunnel(Map<String, Long> funnel) { this.funnel = funnel; }

    @Override
    public String toString() {
        return "DashboardVO{campus=" + campus + ", startDate=" + startDate + ", endDate=" + endDate + "}";
    }
}
