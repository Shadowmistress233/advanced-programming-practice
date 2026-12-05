package com.csu.campusloop.mapper;

import com.csu.campusloop.entity.ItemImage;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 物品图片表 Mapper 接口。
 */
public interface ItemImageMapper {

    List<ItemImage> selectByItemId(@Param("itemId") Integer itemId);

    int batchInsert(@Param("list") List<ItemImage> images);

    int deleteByItemId(@Param("itemId") Integer itemId);
}
