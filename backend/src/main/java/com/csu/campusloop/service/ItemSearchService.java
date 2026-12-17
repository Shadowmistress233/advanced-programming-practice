package com.csu.campusloop.service;

import com.csu.campusloop.dto.ItemSearchQuery;
import com.csu.campusloop.vo.ItemSearchResultVO;

/** 物品检索（模块 08）。两级分类直接复用 CategoryController 提供的分类树。 */
public interface ItemSearchService {

    /** 按查询条件返回在售物品的分页结果。 */
    ItemSearchResultVO search(ItemSearchQuery query);

}
