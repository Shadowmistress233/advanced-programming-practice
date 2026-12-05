package com.csu.campusloop.mapper;

import com.csu.campusloop.entity.Review;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 履约评价表 Mapper 接口。
 */
public interface ReviewMapper {

    Review selectById(@Param("id") Integer id);

    int insert(Review review);

    List<Review> selectByToUserId(@Param("toUserId") Integer toUserId);
}
