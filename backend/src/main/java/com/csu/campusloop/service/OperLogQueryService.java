package com.csu.campusloop.service;

import com.csu.campusloop.config.BizException;
import com.csu.campusloop.config.ErrorCode;
import com.csu.campusloop.dto.PageQuery;
import com.csu.campusloop.entity.OperLog;
import com.csu.campusloop.mapper.OperLogMapper;
import com.csu.campusloop.util.PermissionUtil;
import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.OperLogVO;
import com.csu.campusloop.vo.PageResult;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class OperLogQueryService {
    private final OperLogMapper mapper;

    public OperLogQueryService(OperLogMapper mapper) {
        this.mapper = mapper;
    }

    public PageResult<OperLogVO> list(LoginUser admin, String userName, String operType,
                                    String startTime, String endTime, PageQuery page) {
        PermissionUtil.checkRole(admin, "admin");
        LocalDateTime start = parseTime(startTime);
        LocalDateTime end = parseTime(endTime);
        if (start != null && end != null && end.isBefore(start)) {
            throw new BizException(ErrorCode.PARAM_ERROR, "结束时间不能早于开始时间");
        }
        PageHelper.startPage(page.getNormalizedPage(), page.getNormalizedPageSize());
        List<OperLog> logs = mapper.filter(userName, operType, start, end);
        return PageResult.from(new PageInfo<>(logs), logs.stream().map(OperLogVO::new).toList());
    }

    private static LocalDateTime parseTime(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(text.trim().replace(' ', 'T'));
        } catch (DateTimeParseException ex) {
            throw new BizException(ErrorCode.PARAM_ERROR, "时间格式须为 yyyy-MM-dd HH:mm:ss");
        }
    }
}
