package com.csu.campusloop.mapper;

import com.csu.campusloop.dto.ItemSearchQuery;
import com.csu.campusloop.vo.ItemCardVO;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/** 模块 08 的物品检索。 */
public interface ItemSearchMapper {

    /** 给定一级分类的编号，查出它的可见子分类编号。 */
    List<Integer> selectVisibleChildCategoryIds(@Param("categoryId") Integer categoryId);

    /**
     * 用 ItemSearchMapper.xml 里的同名 SQL 查询在售商品卡片。
     * query 带校区、价格、排序等条件，categoryIds 带要查的分类，keywordPattern 带处理后的关键词。
     */
    List<ItemCardVO> selectOnSaleList(@Param("query") ItemSearchQuery query,
                                     @Param("categoryIds") List<Integer> categoryIds,
                                     @Param("keywordPattern") String keywordPattern);
}
