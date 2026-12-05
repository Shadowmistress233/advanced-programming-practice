package com.csu.campusloop.dto;

/**
 * 我的闲置分页查询入参（GET /api/items/mine）。
 */
public class ItemMineQuery extends PageQuery {

    private Integer status;

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}
