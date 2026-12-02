package com.springbootai.security;

import com.springbootai.bean.User;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Spring 默认以单例方式管理该服务，所有登录会话共享同一实例。
 */
@Service
public class AuthSessionService {
    private static final Duration SESSION_TTL = Duration.ofHours(8);

    private final Map<String, SessionInfo> sessions = new ConcurrentHashMap<>();

    public String createSession(User user) {
        String token = UUID.randomUUID().toString().replace("-", "");
        sessions.put(token, new SessionInfo(
                user.getId(),
                user.getAccount(),
                user.getRole(),
                Instant.now().plus(SESSION_TTL)
        ));
        return token;
    }

    public SessionInfo findSession(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }
        SessionInfo session = sessions.get(token);
        if (session == null) {
            return null;
        }
        if (session.expiresAt().isBefore(Instant.now())) {
            sessions.remove(token);
            return null;
        }
        return session;
    }

    public void removeSession(String token) {
        if (token != null) {
            sessions.remove(token);
        }
    }

    public record SessionInfo(int userId, String account, int role, Instant expiresAt) {
        public boolean admin() {
            return role == 1;
        }
    }
}
