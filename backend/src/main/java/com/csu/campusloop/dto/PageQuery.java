package com.csu.campusloop.dto;

/**
 * 统一分页查询基类（默认 page=1，pageSize=12，上限 50）。
 */
public class PageQuery {

    private Integer page = 1;
    private Integer pageSize = 12;

    public int getNormalizedPage() {
        return (page == null || page < 1) ? 1 : page;
    }

    public int getNormalizedPageSize() {
        if (pageSize == null || pageSize < 1) {
            return 12;
        }
        return Math.min(pageSize, 50);
    }

    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }
    public Integer getPageSize() { return pageSize; }
    public void setPageSize(Integer pageSize) { this.pageSize = pageSize; }
}
