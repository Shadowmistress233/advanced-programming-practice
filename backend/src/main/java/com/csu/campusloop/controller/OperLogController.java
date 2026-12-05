package com.csu.campusloop.controller;

import com.csu.campusloop.dto.PageQuery;
import com.csu.campusloop.service.OperLogQueryService;
import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.OperLogVO;
import com.csu.campusloop.vo.PageResult;
import com.csu.campusloop.vo.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

@RestController
public class OperLogController {
    private final OperLogQueryService service;

    public OperLogController(OperLogQueryService service) {
        this.service = service;
    }

    @GetMapping("/api/admin/audit-logs")
    public Result<PageResult<OperLogVO>> list(
            @SessionAttribute(name = LoginUser.SESSION_KEY, required = false) LoginUser admin,
            @RequestParam(required = false) String userName, @RequestParam(required = false) String operType,
            @RequestParam(required = false) String startTime, @RequestParam(required = false) String endTime,
            PageQuery page) {
        return Result.ok(service.list(admin, userName, operType, startTime, endTime, page));
    }
}
