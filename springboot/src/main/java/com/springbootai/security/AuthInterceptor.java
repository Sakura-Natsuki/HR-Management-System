package com.springbootai.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.springbootai.bean.Result;
import com.springbootai.service.LocalLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    private final AuthSessionService sessionService;
    private final ObjectMapper objectMapper;
    private final LocalLogService logService;

    public AuthInterceptor(
            AuthSessionService sessionService,
            ObjectMapper objectMapper,
            LocalLogService logService) {
        this.sessionService = sessionService;
        this.objectMapper = objectMapper;
        this.logService = logService;
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod()) || isPublicPath(request.getRequestURI())) {
            return true;
        }

        AuthSessionService.SessionInfo session =
                sessionService.findSession(extractToken(request.getHeader("Authorization")));
        if (session == null) {
            logService.warn("AUTH_DENIED", "未登录访问：" + request.getRequestURI());
            writeError(response, HttpStatus.UNAUTHORIZED, "登录状态已失效，请重新登录");
            return false;
        }

        request.setAttribute("authUser", session);
        if (requiresAdmin(request) && !session.admin()) {
            logService.warn("PERMISSION_DENIED", "账号 " + session.account()
                    + " 尝试访问管理员接口：" + request.getRequestURI());
            writeError(response, HttpStatus.FORBIDDEN, "当前账号为普通用户，仅拥有查看权限");
            return false;
        }
        return true;
    }

    private boolean isPublicPath(String path) {
        return "/auth/login".equals(path)
                || "/auth/register".equals(path)
                || "/auth/login-logs".equals(path)
                || "/user/login".equals(path)
                || "/error".equals(path);
    }

    private boolean requiresAdmin(HttpServletRequest request) {
        String path = request.getRequestURI();
        String method = request.getMethod();
        if (path.equals("/ai/config")) {
            return !"GET".equals(method);
        }
        if (path.startsWith("/user")
                || path.startsWith("/page")
                || path.startsWith("/logs")) {
            return true;
        }
        boolean writeMethod = "POST".equals(method)
                || "PUT".equals(method)
                || "DELETE".equals(method)
                || "PATCH".equals(method);
        return writeMethod && (
                path.startsWith("/employees")
                        || path.startsWith("/departments")
                        || path.startsWith("/salaries")
                        || path.startsWith("/attendance")
        );
    }

    private String extractToken(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }
        return authorization.substring(7).trim();
    }

    private void writeError(
            HttpServletResponse response,
            HttpStatus status,
            String message) throws Exception {
        response.setStatus(status.value());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        objectMapper.writeValue(response.getWriter(), Result.error(message));
    }
}
