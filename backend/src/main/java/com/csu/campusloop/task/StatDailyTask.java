package com.csu.campusloop.task;

import com.csu.campusloop.service.StatDailyService;
import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** 凌晨一点汇总完整的前一自然日，补算时可直接调用 StatDailyService.aggregate。 */
@Component
public class StatDailyTask {
    private final StatDailyService service;

    public StatDailyTask(StatDailyService service) {
        this.service = service;
    }

    @Scheduled(cron = "0 0 1 * * *", zone = "Asia/Shanghai")
    public void yesterday() {
        service.aggregate(LocalDate.now(ZoneId.of("Asia/Shanghai")).minusDays(1));
    }
}
