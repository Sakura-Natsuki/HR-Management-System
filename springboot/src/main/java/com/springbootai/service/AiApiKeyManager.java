package com.springbootai.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicReference;

/**
 * API 密钥只保存在当前后端进程内，不会写入文件或返回给前端。
 */
@Service
public class AiApiKeyManager {
    private final AtomicReference<String> runtimeKey = new AtomicReference<>();

    public AiApiKeyManager(@Value("${spring.ai.deepseek.api-key:}") String initialKey) {
        runtimeKey.set(normalize(initialKey));
    }

    public boolean configured() {
        return !currentKey().isBlank();
    }

    public String currentKey() {
        String key = runtimeKey.get();
        return key == null ? "" : key;
    }

    public void update(String apiKey) {
        runtimeKey.set(normalize(apiKey));
    }

    public void clear() {
        runtimeKey.set("");
    }

    private String normalize(String apiKey) {
        if (apiKey == null) {
            return "";
        }
        String value = apiKey.trim();
        return value.isBlank() || "not-configured".equalsIgnoreCase(value) ? "" : value;
    }
}
