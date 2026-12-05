package com.csu.campusloop.mapper;

import com.csu.campusloop.entity.Category;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 物品分类表 Mapper 接口。
 */
public interface CategoryMapper {

    Category selectById(@Param("id") Integer id);

    List<Category> selectAllVisible();

    int insert(Category category);

    int updateById(Category category);
}
