package com.csu.campusloop.controller;

import com.csu.campusloop.vo.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 工程健康检查探针控制器（独立于 50 个业务接口清单之外，仅用于部署启动自检）。
 */
@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public Result<String> health() {
        return Result.ok("up");
    }
}
