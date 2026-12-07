package com.csu.campusloop.interceptor;

import com.csu.campusloop.config.ErrorCode;
import com.csu.campusloop.service.AuthService;
import com.csu.campusloop.vo.LoginUser;
import com.csu.campusloop.vo.Result;
import com.csu.campusloop.vo.UserAuthStateVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URI;
import java.util.regex.Pattern;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录态与实时账号停用状态拦截器（模块 01）：
 * 1. 按 HTTP 方法 + 路径/数字正则精确判定公开白名单；
 * 2. 未登录返回 1002（页面请求重定向 /login）；
 * 3. 已登录实时查库复核 user.status，停用账号立即销毁旧 Session 并返回 1005；
 * 4. 对受保护 POST 写接口校验 Origin/Referer 同源（防 CSRF）。
 */
public class AuthInterceptor implements HandlerInterceptor {

    private static final Pattern ITEM_DETAIL_API = Pattern.compile("^/api/items/\\d+$");
    private static final Pattern ITEM_DETAIL_PAGE = Pattern.compile("^/items/\\d+$");
    private static final Pattern ACTIVITY_DETAIL_API = Pattern.compile("^/api/activities/\\d+$");

    private final AuthService authService;
    private final ObjectMapper objectMapper;

    public AuthInterceptor(AuthService authService, ObjectMapper objectMapper) {
        this.authService = authService;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String method = request.getMethod();
        String path = extractPathWithinContext(request);

        // 安全红线：严禁静态访问电子捐赠凭证目录，一律直接返回 404
        if (path.startsWith("/certificate/")) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return false;
        }

        if (isWhitelisted(method, path)) {
            return true;
        }

        HttpSession session = request.getSession(false);
        LoginUser loginUser = (session != null && session.getAttribute(LoginUser.SESSION_KEY) instanceof LoginUser)
                ? (LoginUser) session.getAttribute(LoginUser.SESSION_KEY)
                : null;

        if (loginUser == null) {
            if (isApiRequest(path)) {
                writeJson(response, Result.fail(ErrorCode.UNAUTHORIZED));
            } else {
                response.sendRedirect(request.getContextPath() + "/login");
            }
            return false;
        }

        // 实时复核账号停用状态，停用账号旧会话即时失效
        UserAuthStateVO state = authService.getAuthState(loginUser.getUserId());
        if (state == null || !Integer.valueOf(1).equals(state.getStatus())) {
            session.invalidate();
            if (isApiRequest(path)) {
                writeJson(response, Result.fail(ErrorCode.ACCOUNT_DISABLED));
            } else {
                response.sendRedirect(request.getContextPath() + "/login?disabled=1");
            }
            return false;
        }

        // 同步最新认证态与角色至 Session
        loginUser.setAuthStatus(state.getAuthStatus());
        loginUser.setRole(state.getRole());

        // 受保护 POST 写接口执行 Origin/Referer 同源校验
        if ("POST".equalsIgnoreCase(method) && isApiRequest(path) && !isSameOrigin(request)) {
            writeJson(response, Result.fail(ErrorCode.FORBIDDEN, "跨站请求被拒绝"));
            return false;
        }

        return true;
    }

    private boolean isWhitelisted(String method, String path) {
        if ("POST".equalsIgnoreCase(method) && "/api/auth/login".equals(path)) {
            return true;
        }
        if ("GET".equalsIgnoreCase(method)) {
            return "/api/health".equals(path)
                    || "/".equals(path)
                    || "/index".equals(path)
                    || "/login".equals(path)
                    || "/index.html".equals(path)
                    || "/favicon.ico".equals(path)
                    || path.startsWith("/assets/")
                    || path.startsWith("/picture/")
                    || "/api/items".equals(path)
                    || ITEM_DETAIL_API.matcher(path).matches()
                    || ITEM_DETAIL_PAGE.matcher(path).matches()
                    || "/api/categories/tree".equals(path)
                    || "/api/recommendations".equals(path)
                    || "/api/skills".equals(path)
                    || "/api/reviews".equals(path)
                    || "/api/donations/verify".equals(path)
                    || "/api/activities".equals(path)
                    || ACTIVITY_DETAIL_API.matcher(path).matches()
                    || path.startsWith("/static/")
                    || path.startsWith("/upload/");
        }
        return false;
    }

    private String extractPathWithinContext(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String ctx = request.getContextPath();
        if (ctx != null && !ctx.isEmpty() && uri.startsWith(ctx)) {
            return uri.substring(ctx.length());
        }
        return uri;
    }

    private boolean isApiRequest(String path) {
        return path.startsWith("/api/");
    }

    private boolean isSameOrigin(HttpServletRequest request) {
        String origin = request.getHeader("Origin");
        String referer = request.getHeader("Referer");
        String candidate = (origin != null && !origin.isBlank()) ? origin : referer;
        if (candidate == null || candidate.isBlank()) {
            // 允许非浏览器客户端（如 curl / Postman / 集成测试）在无 Origin/Referer 时访问
            return true;
        }
        try {
            URI uri = URI.create(candidate);
            String scheme = uri.getScheme();
            String host = uri.getHost();
            if (scheme == null || host == null) {
                return false;
            }
            int uriPort = uri.getPort() != -1 ? uri.getPort() : defaultPort(scheme);
            int reqPort = request.getServerPort() != -1 ? request.getServerPort() : defaultPort(request.getScheme());
            return scheme.equalsIgnoreCase(request.getScheme())
                    && host.equalsIgnoreCase(request.getServerName())
                    && uriPort == reqPort;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private int defaultPort(String scheme) {
        return "https".equalsIgnoreCase(scheme) ? 443 : 80;
    }

    private void writeJson(HttpServletResponse response, Result<?> body) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
