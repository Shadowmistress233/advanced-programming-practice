package com.csu.campusloop.controller;

import com.csu.campusloop.aspect.OperLog;
import com.csu.campusloop.dto.LoginDTO;
import com.csu.campusloop.service.AuthService;
import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.LoginVO;
import com.csu.campusloop.vo.Result;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户认证接口控制器（模块 01：#01 登录、#02 退出）。
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @OperLog(type = "AUTH_LOGIN", desc = "用户登录系统")
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto, HttpServletRequest request) {
        LoginVO loginVO = authService.authenticate(dto);

        HttpSession session = request.getSession(true);
        // 轮换 Session ID 防止会话固定攻击
        request.changeSessionId();

        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(loginVO.getUserId());
        loginUser.setUsername(loginVO.getUsername());
        loginUser.setRealName(loginVO.getRealName());
        loginUser.setRole(loginVO.getRole());
        loginUser.setCampus(loginVO.getCampus());
        loginUser.setAuthStatus(loginVO.getAuthStatus());
        session.setAttribute(LoginUser.SESSION_KEY, loginUser);

        return Result.ok(loginVO);
    }

    @OperLog(type = "AUTH_LOGOUT", desc = "用户安全退出")
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return Result.ok();
    }
}
