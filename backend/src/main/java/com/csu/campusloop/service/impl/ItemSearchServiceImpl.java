package com.csu.campusloop.service.impl;

import com.csu.campusloop.dto.ItemSearchQuery;
import com.csu.campusloop.service.ItemSearchService;
import com.csu.campusloop.vo.CategoryTreeVO;
import com.csu.campusloop.vo.ItemSearchResultVO;
import java.util.List;

/** 完成业务逻辑后注册为 Spring 服务。 */
public class ItemSearchServiceImpl implements ItemSearchService {

    @Override
    public ItemSearchResultVO search(ItemSearchQuery query) {
        throw new UnsupportedOperationException("物品检索尚未实现");
    }

    @Override
    public List<CategoryTreeVO> categoryTree() {
        throw new UnsupportedOperationException("分类树查询尚未实现");
    }
}
