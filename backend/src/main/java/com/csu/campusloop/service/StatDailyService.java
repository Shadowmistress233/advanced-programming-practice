package com.csu.campusloop.service;

import com.csu.campusloop.config.BizException;
import com.csu.campusloop.config.ErrorCode;
import com.csu.campusloop.mapper.StatDailyMapper;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** 日统计写入端。定时任务和指定日期补算走同一个事务。 */
@Service
public class StatDailyService {
    private static final Logger log = LoggerFactory.getLogger(StatDailyService.class);
    private static final List<String> SCOPES = List.of("ALL", "本部", "新校区", "铁道", "湘雅");
    private final StatDailyMapper mapper;

    public StatDailyService(StatDailyMapper mapper) {
        this.mapper = mapper;
    }

    public static String scope(String campus) {
        String scope = campus == null || campus.isBlank() ? "ALL" : campus.trim();
        if (!SCOPES.contains(scope)) {
            throw new BizException(ErrorCode.PARAM_ERROR, "校区有误");
        }
        return scope;
    }

    /** 全校要单独算，同一个用户在不同校区可能都有活动。 */
    @Transactional(rollbackFor = Exception.class)
    public void aggregate(LocalDate statDate) {
        for (String campus : SCOPES) {
            try {
                mapper.upsert(mapper.summarize(statDate, campus));
            } catch (RuntimeException ex) {
                log.error("日统计失败，回滚当日全部校区 date={} campus={}", statDate, campus, ex);
                throw ex;
            }
        }
    }

    /** 供物品模块在浏览量成功加一后调用，必须与浏览更新处于同一事务。 */
    @Transactional(propagation = Propagation.MANDATORY, rollbackFor = Exception.class)
    public void recordView(LocalDate date, String campus) {
        mapper.incrementEvent(date, scope(campus), 1, 0);
    }

    /** 供核销模块在订单首次转为违约且影响一行时调用。 */
    @Transactional(propagation = Propagation.MANDATORY, rollbackFor = Exception.class)
    public void recordDefault(LocalDate date, String campus) {
        mapper.incrementEvent(date, scope(campus), 0, 1);
    }
}
