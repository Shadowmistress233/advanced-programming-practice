package com.csu.campusloop.controller;

import com.csu.campusloop.dto.*;
import com.csu.campusloop.service.ReportService;
import com.csu.campusloop.vo.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ReportController {
    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    @PostMapping("/reports")
    public Result<?> submit(@SessionAttribute(name = LoginUser.SESSION_KEY, required = false) LoginUser user,
                            @Valid @RequestBody ReportSubmission request) {
        return Result.ok(service.submit(user, request));
    }

    @GetMapping("/admin/reports")
    public Result<?> list(@SessionAttribute(name = LoginUser.SESSION_KEY, required = false) LoginUser admin,
                          @RequestParam(required = false) Integer handleStatus,
                          @RequestParam(required = false) String reportType, PageQuery page) {
        return Result.ok(service.list(admin, handleStatus, reportType, page));
    }

    @PostMapping("/admin/reports/{id}/handle")
    public Result<?> handle(@SessionAttribute(name = LoginUser.SESSION_KEY, required = false) LoginUser admin,
                            @PathVariable Integer id, @Valid @RequestBody ReportDecision decision) {
        return Result.ok(service.handle(admin, id, decision));
    }
}
