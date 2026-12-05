package com.csu.campusloop.mapper;

import com.csu.campusloop.entity.CreditLog;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 诚信积分流水表 Mapper 接口。
 */
public interface CreditLogMapper {

    int insert(CreditLog creditLog);

    CreditLog selectById(@Param("id") Integer id);

    List<CreditLog> selectByUserId(@Param("userId") Integer userId);
}
