package com.csu.campusloop.controller;

import com.csu.campusloop.dto.AdminDictRequest;
import com.csu.campusloop.service.AdminDictService;
import com.csu.campusloop.vo.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/dicts")
public class AdminDictController {
    private final AdminDictService service;

    public AdminDictController(AdminDictService service) {
        this.service = service;
    }

    @PostMapping("/{dictType}")
    public Result<?> maintain(@SessionAttribute(name = LoginUser.SESSION_KEY, required = false) LoginUser admin,
                              @PathVariable String dictType, @Valid @RequestBody AdminDictRequest request) {
        return Result.ok(service.maintain(admin, dictType, request));
    }
}
