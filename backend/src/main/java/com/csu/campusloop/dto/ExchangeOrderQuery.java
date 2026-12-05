package com.csu.campusloop.dto;

/**
 * 我的流转查询入参（GET /api/orders/mine）。
 *
 * <p>{@code roleType} 仅允许 {@code from}（我发起的）/{@code to}（我收到的），为空表示两个角色合并查询，
 * 由 Service 做白名单校验，XML 中只用 {@code <if>} 做等值过滤，禁止拼接排序字段。
 */
public class ExchangeOrderQuery extends PageQuery {

    private String roleType;

    private Integer orderStatus;

    public String getRoleType() {
        return roleType;
    }

    public void setRoleType(String roleType) {
        this.roleType = roleType;
    }

    public Integer getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
    }
}