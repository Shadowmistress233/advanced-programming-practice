package com.csu.campusloop.mapper;

import com.csu.campusloop.entity.ActivityJoin;
import org.apache.ibatis.annotations.Param;

/**
 * 活动报名表 Mapper 接口。
 */
public interface ActivityJoinMapper {

    ActivityJoin selectById(@Param("id") Integer id);

    ActivityJoin selectByActivityAndUser(@Param("activityId") Integer activityId,
                                         @Param("userId") Integer userId);

    int insert(ActivityJoin activityJoin);
}
