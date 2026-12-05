package com.csu.campusloop.mapper;

import com.csu.campusloop.entity.Notify;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 站内通知表 Mapper 接口。
 */
public interface NotifyMapper {

    int insert(Notify notify);

    List<Notify> selectByUser(@Param("userId") Integer userId,
                              @Param("notifyType") String notifyType,
                              @Param("isRead") Integer isRead);

    int countUnread(@Param("userId") Integer userId);

    Integer findOwnedId(@Param("id") Integer id, @Param("userId") Integer userId);

    int markReadById(@Param("id") Integer id, @Param("userId") Integer userId);

    int markAllRead(@Param("userId") Integer userId);
}
