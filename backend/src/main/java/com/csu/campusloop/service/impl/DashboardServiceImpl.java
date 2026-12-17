package com.csu.campusloop.service.impl;

import com.csu.campusloop.config.BizException;
import com.csu.campusloop.config.ErrorCode;
import com.csu.campusloop.entity.StatDaily;
import com.csu.campusloop.mapper.StatDailyMapper;
import com.csu.campusloop.service.DashboardService;
import com.csu.campusloop.service.StatDailyService;
import com.csu.campusloop.util.PermissionUtil;
import com.csu.campusloop.vo.DashboardVO;
import com.csu.campusloop.vo.LoginUser;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardServiceImpl implements DashboardService {
    private final StatDailyMapper mapper;

    public DashboardServiceImpl(StatDailyMapper mapper) {
        this.mapper = mapper;
    }

    /** 日任务汇总昨天，所以默认取截至昨天的七个完整自然日。 */
    @Override
    @Transactional(readOnly = true, rollbackFor = Exception.class)
    public DashboardVO query(String campus, LocalDate start, LocalDate end, LoginUser current) {
        PermissionUtil.checkRole(current, "admin");
        String scope = StatDailyService.scope(campus);
        LocalDate last = end == null ? LocalDate.now(ZoneId.of("Asia/Shanghai")).minusDays(1) : end;
        LocalDate first = start == null ? last.minusDays(6) : start;
        if (first.isAfter(last) || first.getYear() < 1000 || last.getYear() > 9999) {
            throw new BizException(ErrorCode.PARAM_ERROR, "请检查统计起止日期");
        }

        DashboardVO result = new DashboardVO();
        result.setCampus(scope);
        result.setStartDate(first);
        result.setEndDate(last);
        // 每次只查一个范围。全校行已经包含各校区，再把各校区加上会重复计算。
        List<StatDaily> days = mapper.selectRange(scope, first, last);
        result.setTrend(days);
        Map<String, Long> totals = new LinkedHashMap<>();
        totals.put("publishCount", sum(days, StatDaily::getPublishCount));
        totals.put("viewCount", sum(days, StatDaily::getViewCount));
        totals.put("orderCount", sum(days, StatDaily::getOrderCount));
        totals.put("finishCount", sum(days, StatDaily::getFinishCount));
        totals.put("exchangeCount", sum(days, StatDaily::getExchangeCount));
        totals.put("consignCount", sum(days, StatDaily::getConsignCount));
        totals.put("donationCount", sum(days, StatDaily::getDonationCount));
        totals.put("defaultCount", sum(days, StatDaily::getDefaultCount));
        result.setTotals(totals);
        // 先汇总再相除。例如两天分别违约 1/2、0/8，区间违约率就是 1/10。
        result.setDefaultRate(percent(totals.get("defaultCount"), totals.get("orderCount")));

        Map<String, Long> funnel = new LinkedHashMap<>();
        funnel.put("发布", totals.get("publishCount"));
        funnel.put("浏览", totals.get("viewCount"));
        funnel.put("意向", totals.get("orderCount"));
        funnel.put("成交", totals.get("finishCount"));
        result.setFunnel(funnel);

        Map<String, BigDecimal> modes = new LinkedHashMap<>();
        long totalModes = totals.get("exchangeCount") + totals.get("consignCount");
        if (totalModes > 0) {
            modes.put("以物易物", percent(totals.get("exchangeCount"), totalModes));
            modes.put("低价寄售", percent(totals.get("consignCount"), totalModes));
        }
        result.setTradeModeShare(modes);

        Map<String, BigDecimal> shares = new LinkedHashMap<>();
        long published = totals.get("publishCount");
        if (published > 0) {
            for (Map<String, Object> row : mapper.categoryCounts(scope, first, last)) {
                long count = ((Number) row.get("amount")).longValue();
                shares.merge((String) row.get("name"), percent(count, published), BigDecimal::add);
            }
        }
        result.setCategoryShare(shares);
        return result;
    }

    private static long sum(List<StatDaily> days, Function<StatDaily, Integer> column) {
        return days.stream().map(column).filter(java.util.Objects::nonNull).mapToLong(Integer::longValue).sum();
    }

    private static BigDecimal percent(long count, long total) {
        if (total == 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return BigDecimal.valueOf(count).movePointRight(2)
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
    }
}
