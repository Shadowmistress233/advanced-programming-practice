package com.csu.campusloop.mapper;

import com.csu.campusloop.entity.Item;
import java.math.BigDecimal;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 闲置物品表 Mapper 接口。
 */
public interface ItemMapper {

    Item selectById(@Param("id") Integer id);

    int insert(Item item);

    int updateEditableByOwner(Item item);

    int countActiveByOwner(@Param("ownerId") Integer ownerId);

    BigDecimal selectAvgConsignPrice(@Param("categoryId") Integer categoryId);

    int changeStatus(@Param("id") Integer id,
                     @Param("expectStatus") Integer expectStatus,
                     @Param("targetStatus") Integer targetStatus);

    int offShelfByOwner(@Param("id") Integer id, @Param("ownerId") Integer ownerId);

    int logicalDeleteByOwner(@Param("id") Integer id, @Param("ownerId") Integer ownerId);

    int incrementViewCount(@Param("id") Integer id);

    List<Item> selectMine(@Param("ownerId") Integer ownerId, @Param("status") Integer status);

    List<Item> selectOnSaleList(@Param("categoryId") Integer categoryId,
                                @Param("campus") String campus,
                                @Param("tradeMode") String tradeMode,
                                @Param("keyword") String keyword);
}
