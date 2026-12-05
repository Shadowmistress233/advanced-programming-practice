package com.csu.campusloop.mapper;

import com.csu.campusloop.entity.StatDaily;
import java.time.LocalDate;
import org.apache.ibatis.annotations.Param;

/**
 * 统计日表 Mapper 接口。
 */
public interface StatDailyMapper {

    StatDaily selectByDateAndCampus(@Param("statDate") LocalDate statDate,
                                    @Param("campus") String campus);

    int upsert(StatDaily statDaily);
}
