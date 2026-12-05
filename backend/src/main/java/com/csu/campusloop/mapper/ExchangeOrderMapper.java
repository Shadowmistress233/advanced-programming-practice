package com.csu.campusloop.mapper;

import com.csu.campusloop.entity.ExchangeOrder;
import com.csu.campusloop.vo.ExchangeOrderVO;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 流转单表 Mapper 接口。
 *
 * <p>模块 03 扩展方法：接单确认、取消、双角色分页、两段超时关单。
 * 所有状态变更一律走“带前置状态条件的 UPDATE + 影响行数判定”，禁止“先查后改”。
 */
public interface ExchangeOrderMapper {

    ExchangeOrder selectById(@Param("id") Integer id);

    ExchangeOrder selectByOrderNo(@Param("orderNo") String orderNo);

    int insert(ExchangeOrder order);

    int updateStatus(@Param("id") Integer id,
                     @Param("expectStatus") Integer expectStatus,
                     @Param("targetStatus") Integer targetStatus);

    /**
     * 接单确认：0 -> 1 并写入 confirm_time（48 小时未预约超时的起算点）。
     */
    int confirmOrder(@Param("id") Integer id);

    /**
     * 取消流转：按原状态条件更新为 4 已取消，并记录取消原因。
     */
    int cancelOrder(@Param("id") Integer id,
                    @Param("expectStatus") Integer expectStatus,
                    @Param("closeReason") String closeReason);

    /**
     * 我的流转分页（含目标物品、换出物品与对方昵称的联表字段）。
     * {@code roleType} 与 {@code orderStatus} 均为可空等值过滤，排序固定不暴露给前端。
     */
    List<ExchangeOrderVO> selectMinePage(@Param("userId") Integer userId,
                                         @Param("roleType") String roleType,
                                         @Param("orderStatus") Integer orderStatus);

    /**
     * 两段超时关单候选：0 待确认超 pendingDeadline、1 已确认超 confirmedDeadline。
     */
    List<ExchangeOrder> selectTimeoutOrders(@Param("pendingDeadline") LocalDateTime pendingDeadline,
                                            @Param("confirmedDeadline") LocalDateTime confirmedDeadline);

    /**
     * 超时关单（0 待确认 -> 4）：仅当仍未接单且创建时间已超阈值时生效，保证巡检幂等。
     */
    int closePendingTimeout(@Param("id") Integer id, @Param("deadline") LocalDateTime deadline);

    /**
     * 超时关单（1 已确认 -> 4）：仅当仍未预约且确认时间已超阈值时生效，保证巡检幂等。
     */
    int closeConfirmedTimeout(@Param("id") Integer id, @Param("deadline") LocalDateTime deadline);
}