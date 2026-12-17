package com.csu.campusloop.mapper;

import com.csu.campusloop.entity.StatDaily;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * 统计日表 Mapper 接口。
 */
public interface StatDailyMapper {

    StatDaily selectByDateAndCampus(@Param("statDate") LocalDate statDate,
                                    @Param("campus") String campus);

    /** 只重算能从明细还原的指标。 */
    StatDaily summarize(@Param("statDate") LocalDate date, @Param("campus") String campus);

    List<StatDaily> selectRange(@Param("campus") String campus, @Param("start") LocalDate start,
                                @Param("end") LocalDate end);

    List<Map<String, Object>> categoryCounts(@Param("campus") String campus,
                                              @Param("start") LocalDate start, @Param("end") LocalDate end);

    /** 在业务事务内调用，一次同时增加物品所在校区与全校的计数。 */
    int incrementEvent(@Param("statDate") LocalDate date, @Param("campus") String campus,
                       @Param("views") int views, @Param("defaults") int defaults);

    int upsert(StatDaily statDaily);
}
