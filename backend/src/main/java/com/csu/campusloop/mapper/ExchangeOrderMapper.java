package com.csu.campusloop.mapper;

import com.csu.campusloop.entity.ExchangeOrder;
import org.apache.ibatis.annotations.Param;

/**
 * 流转单表 Mapper 接口。
 */
public interface ExchangeOrderMapper {

    ExchangeOrder selectById(@Param("id") Integer id);

    ExchangeOrder selectByOrderNo(@Param("orderNo") String orderNo);

    int insert(ExchangeOrder order);

    int updateStatus(@Param("id") Integer id,
                     @Param("expectStatus") Integer expectStatus,
                     @Param("targetStatus") Integer targetStatus);
}
