package com.csu.campusloop.mapper;

import com.csu.campusloop.entity.Activity;
import org.apache.ibatis.annotations.Param;

/**
 * 活动表 Mapper 接口。
 */
public interface ActivityMapper {

    Activity selectById(@Param("id") Integer id);

    int insert(Activity activity);

    int decrementRemainQuota(@Param("id") Integer id);
}
