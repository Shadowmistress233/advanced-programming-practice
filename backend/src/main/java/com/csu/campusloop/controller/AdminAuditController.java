package com.csu.campusloop.controller;

import com.csu.campusloop.dto.*;
import com.csu.campusloop.service.AdminAuditService;
import com.csu.campusloop.vo.*;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/items")
public class AdminAuditController {
    private final AdminAuditService service;

    public AdminAuditController(AdminAuditService service) {
        this.service = service;
    }

    @GetMapping("/pending")
    public Result<?> pending(@SessionAttribute(name = LoginUser.SESSION_KEY, required = false) LoginUser admin,
                             @RequestParam(required = false) String campus,
                             @RequestParam(required = false) Integer categoryId, PageQuery page) {
        return Result.ok(service.pending(admin, campus, categoryId, page));
    }

    @PostMapping("/audit")
    public Result<?> audit(@SessionAttribute(name = LoginUser.SESSION_KEY, required = false) LoginUser admin,
                           @Valid @RequestBody AuditDecision request) {
        return Result.ok(Map.of("processedCount", service.audit(admin, request)));
    }
}
