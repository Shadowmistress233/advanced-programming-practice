package com.csu.campusloop.mapper;

import com.csu.campusloop.entity.OperLog;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 操作日志表 Mapper 接口。
 */
public interface OperLogMapper {

    int insert(OperLog operLog);

    List<OperLog> selectList(@Param("userName") String userName,
                             @Param("operType") String operType);
}
