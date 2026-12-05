package com.csu.campusloop.task;

import com.csu.campusloop.service.ExchangeOrderService;
import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 流转单超时巡检任务（模块 03 承接前两段，第三段“面交后超时违约”由模块 05 定时任务承接）。
 *
 * <p>每小时整点执行一次：
 * <ul>
 *   <li>0 待确认：创建超 24 小时未接单 → 4 已取消；</li>
 *   <li>1 已确认：确认超 48 小时未预约 → 4 已取消。</li>
 * </ul>
 * 关闭与成对解锁均使用带状态与时间条件的 UPDATE，巡检重复执行只会有一次影响行数为 1，天然幂等；
 * 每单独立事务且单笔异常不中断整批，失败单据由下次巡检自动重试。
 */
@Component
public class ExchangeOrderTimeoutTask {

    private static final Logger log = LoggerFactory.getLogger(ExchangeOrderTimeoutTask.class);

    private final ExchangeOrderService exchangeOrderService;

    public ExchangeOrderTimeoutTask(ExchangeOrderService exchangeOrderService) {
        this.exchangeOrderService = exchangeOrderService;
    }

    @Scheduled(cron = "0 0 * * * ?")
    public void inspectTimeoutOrders() {
        try {
            int closed = exchangeOrderService.closeTimeoutOrders(LocalDateTime.now());
            if (closed > 0) {
                log.info("Exchange order timeout inspection finished, closed={}", closed);
            }
        } catch (Exception ex) {
            // 定时任务异常不得影响容器，本轮失败由下次巡检自动重试
            log.error("Exchange order timeout inspection failed", ex);
        }
    }
}