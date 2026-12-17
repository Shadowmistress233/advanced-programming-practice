package com.csu.campusloop.vo;

import java.util.List;

/** 物品检索分页结果及空结果时的推荐列表。 */
public class ItemSearchResultVO extends PageResult<ItemCardVO> {

    private List<ItemCardVO> fallbackList = List.of();

    public List<ItemCardVO> getFallbackList() {
        return fallbackList;
    }

    public void setFallbackList(List<ItemCardVO> fallbackList) {
        this.fallbackList = fallbackList;
    }

    @Override
    public String toString() {
        return "ItemSearchResultVO{total=" + getTotal() + ", list=" + getList()
                + ", pages=" + getPages() + ", pageNum=" + getPageNum() + ", pageSize=" + getPageSize()
                + ", fallbackList=" + fallbackList + "}";
    }
}
