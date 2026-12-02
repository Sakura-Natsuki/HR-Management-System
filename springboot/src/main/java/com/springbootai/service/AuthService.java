package com.springbootai.service;

import com.springbootai.bean.JsonResponse;
import com.springbootai.bean.LoginRequest;
import com.springbootai.bean.LoginResponse;
import com.springbootai.bean.RegisterRequest;
import com.springbootai.bean.Result;
import com.springbootai.bean.User;
import com.springbootai.mapper.UserMapper;
import com.springbootai.security.AuthSessionService;
import com.springbootai.security.LoginProtectionService;
import com.springbootai.util.PasswordUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 登录服务由 Spring 以单例方式创建，并统一处理会话、保护和登录日志。
 */
@Service
public class AuthService {
    private static final String LOGIN_SCOPE = "login";
    private static final String REGISTER_SCOPE = "register";

    private final UserMapper userMapper;
    private final AuthSessionService sessionService;
    private final LoginProtectionService protectionService;
    private final LocalLogService logService;

    public AuthService(
            UserMapper userMapper,
            AuthSessionService sessionService,
            LoginProtectionService protectionService,
            LocalLogService logService) {
        this.userMapper = userMapper;
        this.sessionService = sessionService;
        this.protectionService = protectionService;
        this.logService = logService;
    }

    public JsonResponse<?> login(LoginRequest request) {
        String account = normalizeAccount(request == null ? null : request.getAccount());
        String password = request == null ? null : request.getPassword();

        LoginProtectionService.AttemptCheck check =
                protectionService.check(LOGIN_SCOPE, account);
        if (!check.allowed()) {
            logService.warn("LOGIN_BLOCKED", "账号 " + account + " 仍处于登录保护期");
            return Result.error("连续登录失败 10 次，请在 "
                    + check.remainingSeconds() + " 秒后重试");
        }

        User user = account.isBlank() ? null : userMapper.findByAccount(account);
        if (user == null || !PasswordUtils.matches(password, user.getPassword())) {
            LoginProtectionService.FailureResult failure =
                    protectionService.recordFailure(LOGIN_SCOPE, account);
            if (failure.locked()) {
                logService.warn("LOGIN_LOCKED", "账号 " + account + " 连续失败 10 次，锁定 30 秒");
                return Result.error("连续登录失败 10 次，账号已锁定 30 秒");
            }
            logService.warn("LOGIN_FAIL", "账号 " + account + " 登录失败");
            return Result.error("账号或密码错误");
        }

        protectionService.clear(LOGIN_SCOPE, account);
        user.setPassword(null);
        String token = sessionService.createSession(user);
        boolean admin = user.getRole() == 1;
        LoginResponse response = new LoginResponse(
                token,
                user,
                admin ? "管理员" : "普通用户",
                admin
                        ? List.of("data:read", "data:write", "user:manage", "log:view")
                        : List.of("data:read", "ai:analyze")
        );
        logService.info("LOGIN_SUCCESS", "账号 " + account + " 登录成功，角色="
                + response.getRoleName());
        return Result.success(response);
    }

    public JsonResponse<?> register(RegisterRequest request) {
        String account = normalizeAccount(request == null ? null : request.getAccount());
        String password = request == null ? null : request.getPassword();

        LoginProtectionService.AttemptCheck check =
                protectionService.check(REGISTER_SCOPE, account);
        if (!check.allowed()) {
            logService.warn("REGISTER_BLOCKED", "账号 " + account + " 仍处于注册保护期");
            return Result.error("注册失败次数过多，请在 "
                    + check.remainingSeconds() + " 秒后重试");
        }

        String validationError = validateRegistration(account, password);
        if (validationError != null) {
            return registrationFailure(account, validationError);
        }
        if (userMapper.findByAccount(account) != null) {
            return registrationFailure(account, "账号已存在");
        }

        User user = new User();
        user.setAccount(account);
        user.setPassword(PasswordUtils.sha256(password));
        user.setRealName(request.getRealName() == null || request.getRealName().isBlank()
                ? "普通用户" : request.getRealName().trim());
        user.setEnterpriseName("人事管理系统");
        user.setRole(0);
        try {
            if (userMapper.insertUser(user) <= 0) {
                return registrationFailure(account, "注册失败，请稍后重试");
            }
            protectionService.clear(REGISTER_SCOPE, account);
            user.setPassword(null);
            logService.info("REGISTER_SUCCESS", "账号 " + account + " 注册成功");
            return Result.success(user);
        } catch (DataIntegrityViolationException exception) {
            return registrationFailure(account, "账号已存在");
        } catch (RuntimeException exception) {
            logService.error("REGISTER_ERROR", "账号 " + account + " 注册发生系统异常");
            return Result.error("注册失败，请稍后重试");
        }
    }

    public void logout(String token) {
        AuthSessionService.SessionInfo session = sessionService.findSession(token);
        sessionService.removeSession(token);
        if (session != null) {
            logService.info("LOGIN_LOGOUT", "账号 " + session.account() + " 已退出登录");
        }
    }

    private JsonResponse<?> registrationFailure(String account, String message) {
        LoginProtectionService.FailureResult failure =
                protectionService.recordFailure(REGISTER_SCOPE, account);
        if (failure.locked()) {
            logService.warn("REGISTER_LOCKED", "账号 " + account + " 连续注册失败 10 次，锁定 30 秒");
            return Result.error("注册失败次数过多，账号已锁定 30 秒");
        }
        logService.warn("REGISTER_FAIL", "账号 " + account + " 注册失败：" + message);
        return Result.error(message);
    }

    private String validateRegistration(String account, String password) {
        if (account == null || account.isBlank()) {
            return "账号不能为空";
        }
        if (account.length() < 3 || account.length() > 64) {
            return "账号长度应为 3 至 64 位";
        }
        if (password == null || password.length() < 6) {
            return "密码至少需要 6 位";
        }
        return null;
    }

    private String normalizeAccount(String account) {
        return account == null ? "" : account.trim();
    }
}
