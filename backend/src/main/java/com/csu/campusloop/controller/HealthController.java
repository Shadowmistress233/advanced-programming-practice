package com.csu.campusloop.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 工程健康检查探针控制器（独立于 50 个业务接口清单之外，仅用于部署启动自检）。
 */
@RestController
@RequestMapping("/api")
public class HealthController {

    /**
     * 工程存活探针接口：GET /api/health
     * 返回标准结构 {"code":0,"msg":"ok","data":"up"}。
     */
    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("code", 0);
        result.put("msg", "ok");
        result.put("data", "up");
        return result;
    }
}
