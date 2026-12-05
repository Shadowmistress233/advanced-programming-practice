package com.csu.campusloop.mapper;

import com.csu.campusloop.entity.Report;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 举报表 Mapper 接口（兼积分申诉工单）。
 */
public interface ReportMapper {

    Report selectById(@Param("id") Integer id);

    int insert(Report report);

    List<Report> selectByStatus(@Param("handleStatus") Integer handleStatus);
}
