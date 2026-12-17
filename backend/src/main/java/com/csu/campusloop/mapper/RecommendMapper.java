package com.csu.campusloop.mapper;

import com.csu.campusloop.vo.RecommendItemVO;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/** 推荐专用查询。分类列表和物品列表都为空时，按数据库浏览量取热门。 */
public interface RecommendMapper {
    List<RecommendItemVO> selectCandidates(@Param("campus") String campus,
                                           @Param("categories") List<Integer> categories,
                                           @Param("ids") List<Integer> ids);
}
