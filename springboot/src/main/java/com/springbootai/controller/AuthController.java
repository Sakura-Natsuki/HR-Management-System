package com.springbootai.controller;

import com.springbootai.bean.JsonResponse;
import com.springbootai.bean.LogEntry;
import com.springbootai.bean.LoginRequest;
import com.springbootai.bean.RegisterRequest;
import com.springbootai.service.AuthService;
import com.springbootai.service.LocalLogService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/auth")
@CrossOrigin
public class AuthController {
    private final AuthService authService;
    private final LocalLogService logService;

    public AuthController(AuthService authService, LocalLogService logService) {
        this.authService = authService;
        this.logService = logService;
    }

    @PostMapping("/login")
    public JsonResponse<?> login(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/register")
    public JsonResponse<?> register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @GetMapping("/login-logs")
    public List<LogEntry> loginLogs(@RequestParam(defaultValue = "3") int limit) {
        return logService.recentLoginLogs(limit);
    }

    @PostMapping("/logout")
    public JsonResponse<?> logout(
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        authService.logout(extractToken(authorization));
        return com.springbootai.bean.Result.success("退出成功");
    }

    private String extractToken(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }
        return authorization.substring(7).trim();
    }
}
