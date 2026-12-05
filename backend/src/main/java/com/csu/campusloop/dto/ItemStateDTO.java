package com.csu.campusloop.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 物品下架或逻辑删除入参（POST /api/items/{id}/state）。
 */
public class ItemStateDTO {

    /** 枚举：offShelf（下架）或 delete（逻辑删除） */
    @NotBlank(message = "操作类型不能为空")
    private String action;

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
}
