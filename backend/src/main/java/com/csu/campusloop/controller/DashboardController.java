package com.csu.campusloop.controller;

import com.csu.campusloop.config.BizException;
import com.csu.campusloop.config.ErrorCode;
import com.csu.campusloop.service.DashboardService;
import com.csu.campusloop.util.DashboardExcel;
import com.csu.campusloop.util.PermissionUtil;
import com.csu.campusloop.vo.DashboardVO;
import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.Result;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;

@RestController
@RequestMapping("/api/admin/dashboard")
public class DashboardController {
    private static final Logger log = LoggerFactory.getLogger(DashboardController.class);
    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping
    public Result<DashboardVO> query(@RequestParam(value = "campus", required = false) String campus,
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            @SessionAttribute(value = LoginUser.SESSION_KEY, required = false) LoginUser current) {
        PermissionUtil.checkRole(current, "admin");
        return Result.ok(service.query(campus, start, end, current));
    }

    /** 先鉴权和查数据，再设置文件响应头，以便业务异常仍能返回 JSON。 */
    @GetMapping("/export")
    public void export(@RequestParam(value = "campus", required = false) String campus,
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
            @SessionAttribute(value = LoginUser.SESSION_KEY, required = false) LoginUser current,
            HttpServletResponse response) {
        PermissionUtil.checkRole(current, "admin");
        DashboardVO data = service.query(campus, start, end, current);
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", ContentDisposition.attachment()
                    .filename(DashboardExcel.filename(data), StandardCharsets.UTF_8).build().toString());
            DashboardExcel.write(data, response.getOutputStream());
        } catch (Exception ex) {
            log.error("运营报表导出失败", ex);
            if (!response.isCommitted()) {
                response.reset();
                throw new BizException(ErrorCode.SYSTEM_ERROR, "运营报表导出失败");
            }
        }
    }
}
