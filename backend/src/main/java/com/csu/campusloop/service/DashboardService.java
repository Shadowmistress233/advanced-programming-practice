package com.csu.campusloop.service;

import com.csu.campusloop.vo.DashboardVO;
import com.csu.campusloop.vo.LoginUser;
import java.time.LocalDate;

public interface DashboardService {
    /** 查询和导出都要先校验管理员身份，再读取相同的统计结果。 */
    DashboardVO query(String campus, LocalDate start, LocalDate end, LoginUser current);
}
