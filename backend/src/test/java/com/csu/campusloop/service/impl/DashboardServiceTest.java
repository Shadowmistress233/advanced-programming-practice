package com.csu.campusloop.service.impl;

import com.csu.campusloop.config.BizException;
import com.csu.campusloop.config.ErrorCode;
import com.csu.campusloop.entity.StatDaily;
import com.csu.campusloop.mapper.StatDailyMapper;
import com.csu.campusloop.util.DashboardExcel;
import com.csu.campusloop.vo.DashboardVO;
import com.csu.campusloop.vo.LoginUser;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.Test;
import static org.junit.Assert.*;

public class DashboardServiceTest {
    private final LocalDate start = LocalDate.of(2026, 12, 1);
    private final LocalDate end = start.plusDays(1);
    private final LoginUser user = new LoginUser();
    private final DashboardServiceImpl service = new DashboardServiceImpl(new DailyRows());

    @Test
    public void rejectsInvalidRoleAndRangeBeforeQuery() {
        assertEquals(ErrorCode.UNAUTHORIZED, assertThrows(BizException.class,
                () -> service.query(null, start, end, null)).getErrorCode());
        user.setUserId(1);
        for (String role : List.of("student", "club")) {
            user.setRole(role);
            assertEquals(ErrorCode.FORBIDDEN, assertThrows(BizException.class,
                    () -> service.query(null, start, end, user)).getErrorCode());
        }
        user.setRole("admin");
        assertEquals(ErrorCode.PARAM_ERROR, assertThrows(BizException.class,
                () -> service.query(null, end, start, user)).getErrorCode());
        assertEquals(ErrorCode.PARAM_ERROR, assertThrows(BizException.class,
                () -> service.query("不存在", start, end, user)).getErrorCode());
    }

    @Test
    public void computesWeightedRateAndExportsSameTotals() throws Exception {
        user.setUserId(1);
        user.setRole("admin");
        DashboardVO data = service.query(null, start, end, user);
        assertEquals("ALL", data.getCampus());
        assertEquals(new BigDecimal("10.00"), data.getDefaultRate());
        assertEquals(new BigDecimal("20.00"), data.getTradeModeShare().get("以物易物"));
        assertEquals(new BigDecimal("100.00"), data.getCategoryShare().get("书籍"));
        assertEquals(List.of("发布", "浏览", "意向", "成交"), List.copyOf(data.getFunnel().keySet()));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        DashboardExcel.write(data, out);
        try (XSSFWorkbook report = new XSSFWorkbook(new ByteArrayInputStream(out.toByteArray()))) {
            assertEquals("10.00%", report.getSheetAt(0).getRow(1).getCell(1).getStringCellValue());
            assertEquals(10, report.getSheetAt(0).getRow(5).getCell(3).getNumericCellValue(), 0);
            assertEquals("书籍", report.getSheetAt(1).getRow(1).getCell(0).getStringCellValue());
        }
    }

    @Test
    public void missingDaysAreNotInvented() {
        user.setUserId(1);
        user.setRole("admin");
        DashboardVO empty = service.query("铁道", null, end, user);
        assertEquals(end.minusDays(6), empty.getStartDate());
        assertTrue(empty.getTrend().isEmpty());
        assertEquals(new BigDecimal("0.00"), empty.getDefaultRate());
        assertTrue(empty.getCategoryShare().isEmpty());
    }

    /** 两天的订单量不相等，能发现把每日违约率直接平均的错误。 */
    private static class DailyRows implements StatDailyMapper {
        public List<StatDaily> selectRange(String campus, LocalDate start, LocalDate end) {
            if (!"ALL".equals(campus)) {
                return List.of();
            }
            StatDaily first = new StatDaily();
            first.setStatDate(start);
            first.setPublishCount(1);
            first.setOrderCount(2);
            first.setExchangeCount(2);
            first.setDefaultCount(1);
            StatDaily second = new StatDaily();
            second.setStatDate(end);
            second.setOrderCount(8);
            second.setConsignCount(8);
            return List.of(first, second);
        }

        public List<Map<String, Object>> categoryCounts(String campus, LocalDate start, LocalDate end) {
            return List.of(Map.of("name", "书籍", "amount", 1L));
        }

        public StatDaily selectByDateAndCampus(LocalDate date, String campus) { throw new AssertionError(); }
        public StatDaily summarize(LocalDate date, String campus) { throw new AssertionError(); }
        public int incrementEvent(LocalDate date, String campus, int views, int defaults) { throw new AssertionError(); }
        public int upsert(StatDaily row) { throw new AssertionError(); }
    }
}
