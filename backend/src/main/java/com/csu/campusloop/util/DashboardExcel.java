package com.csu.campusloop.util;

import com.csu.campusloop.entity.StatDaily;
import com.csu.campusloop.vo.DashboardVO;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Map;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

/** 流式写出运营报表，内存中最多保留一百行。 */
public final class DashboardExcel {
    private DashboardExcel() {}

    public static String filename(DashboardVO data) {
        return "运营统计-" + scope(data) + "-" + data.getStartDate() + "-" + data.getEndDate() + ".xlsx";
    }

    private static String scope(DashboardVO data) {
        return "ALL".equals(data.getCampus()) ? "全校" : data.getCampus();
    }

    public static void write(DashboardVO data, OutputStream out) throws IOException {
        SXSSFWorkbook book = new SXSSFWorkbook(100);
        try (book) {
            Sheet sheet = book.createSheet("运营日报");
            sheet.setDefaultColumnWidth(16);
            sheet.createFreezePane(1, 3);
            row(sheet, "校区", scope(data), "起始日", data.getStartDate(), "结束日", data.getEndDate());
            row(sheet, "已记录违约率", data.getDefaultRate() + "%", "有记录的天数", data.getTrend().size());
            row(sheet, "日期", "发布数", "浏览次数", "意向单数", "成交单数", "交换单数", "寄售单数",
                    "捐赠通过数", "违约单数", "活跃用户数");
            for (StatDaily day : data.getTrend()) {
                row(sheet, day.getStatDate(), day.getPublishCount(), day.getViewCount(), day.getOrderCount(),
                        day.getFinishCount(), day.getExchangeCount(), day.getConsignCount(), day.getDonationCount(),
                        day.getDefaultCount(), day.getActiveUserCount());
            }
            Map<String, Long> t = data.getTotals();
            // 日活按人去重，跨日直接相加会重复统计，因此合计行不填写区间活跃人数。
            row(sheet, "合计", t.get("publishCount"), t.get("viewCount"), t.get("orderCount"),
                    t.get("finishCount"), t.get("exchangeCount"), t.get("consignCount"),
                    t.get("donationCount"), t.get("defaultCount"));
            row(sheet, "浏览与违约仅含已采集事件，未采集期间的零值不代表没有发生。");
            Sheet shares = book.createSheet("分类与流转占比");
            shares.setDefaultColumnWidth(22);
            row(shares, "分类", "发布占比（%）");
            data.getCategoryShare().forEach((key, value) -> row(shares, key, value));
            row(shares, "流转方式", "意向单占比（%）");
            data.getTradeModeShare().forEach((key, value) -> row(shares, key, value));
            book.write(out);
        } finally {
            book.dispose();
        }
    }

    /** 数字写成数值单元格，分类名始终按普通文本写入。 */
    private static void row(Sheet sheet, Object... values) {
        Row row = sheet.createRow(sheet.getPhysicalNumberOfRows());
        for (int i = 0; i < values.length; i++) {
            if (values[i] instanceof Number number) {
                row.createCell(i).setCellValue(number.doubleValue());
            } else if (values[i] != null) {
                row.createCell(i).setCellValue(values[i].toString());
            }
        }
    }
}
