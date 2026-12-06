package com.csu.campusloop.service;

import com.csu.campusloop.dto.ItemSearchQuery;
import com.csu.campusloop.vo.CategoryTreeVO;
import com.csu.campusloop.vo.ItemSearchResultVO;
import java.util.List;

/** 物品检索与分类查询服务（模块 08）。 */
public interface ItemSearchService {

    /** 按查询条件返回在售物品的分页结果。 */
    ItemSearchResultVO search(ItemSearchQuery query);

    /** 返回启用的两级物品分类。 */
    List<CategoryTreeVO> categoryTree();
}
