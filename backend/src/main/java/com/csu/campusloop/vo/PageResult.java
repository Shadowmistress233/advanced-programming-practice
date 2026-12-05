package com.csu.campusloop.vo;

import com.github.pagehelper.PageInfo;
import java.util.Collections;
import java.util.List;

/**
 * 统一分页出参：对齐《03-01》PageInfo<T>{total, list, pages} 协议。
 */
public class PageResult<T> {

    private long total;
    private List<T> list;
    private int pages;
    private int pageNum;
    private int pageSize;

    public PageResult() {
        this.list = Collections.emptyList();
    }

    public PageResult(long total, List<T> list, int pages, int pageNum, int pageSize) {
        this.total = total;
        this.list = list != null ? list : Collections.emptyList();
        this.pages = pages;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
    }

    public static <T> PageResult<T> from(PageInfo<?> pageInfo, List<T> voList) {
        return new PageResult<>(
                pageInfo.getTotal(),
                voList,
                pageInfo.getPages(),
                pageInfo.getPageNum(),
                pageInfo.getPageSize()
        );
    }

    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
    public List<T> getList() { return list; }
    public void setList(List<T> list) { this.list = list; }
    public int getPages() { return pages; }
    public void setPages(int pages) { this.pages = pages; }
    public int getPageNum() { return pageNum; }
    public void setPageNum(int pageNum) { this.pageNum = pageNum; }
    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }
}
