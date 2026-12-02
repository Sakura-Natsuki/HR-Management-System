package com.springbootai.controller;

import com.springbootai.bean.AiConfigResponse;
import com.springbootai.bean.ApiKeyUpdateRequest;
import com.springbootai.bean.ChatRequest;
import com.springbootai.bean.JsonResponse;
import com.springbootai.bean.Result;
import com.springbootai.service.AiSummaryService;
import com.springbootai.service.AiApiKeyManager;
import com.springbootai.service.DeepSeekClient;
import com.springbootai.service.LocalLogService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
@CrossOrigin
public class AiController {
    private final AiSummaryService aiSummaryService;
    private final LocalLogService logService;
    private final AiApiKeyManager apiKeyManager;
    private final DeepSeekClient deepSeekClient;

    public AiController(
            AiSummaryService aiSummaryService,
            LocalLogService logService,
            AiApiKeyManager apiKeyManager,
            DeepSeekClient deepSeekClient) {
        this.aiSummaryService = aiSummaryService;
        this.logService = logService;
        this.apiKeyManager = apiKeyManager;
        this.deepSeekClient = deepSeekClient;
    }

    @PostMapping("/summary")
    public JsonResponse<String> summary(@RequestBody(required = false) ChatRequest request) {
        try {
            String focus = request == null ? null : request.getMessage();
            String content = aiSummaryService.summarize(focus);
            return Result.success(content);
        } catch (Exception exception) {
            logService.warn("AI_ERROR", "AI 分析调用失败：" + exception.getClass().getSimpleName());
            return Result.error("AI 分析服务暂时不可用，请检查模型配置或网络后重试");
        }
    }

    @org.springframework.web.bind.annotation.GetMapping("/config")
    public AiConfigResponse config() {
        return currentConfig();
    }

    @PostMapping("/config")
    public JsonResponse<?> updateConfig(
            @RequestBody ApiKeyUpdateRequest request) {
        String apiKey = request == null ? null : request.getApiKey();
        if (apiKey == null || apiKey.trim().length() < 8) {
            return Result.error("API Key 格式不正确");
        }
        if (!deepSeekClient.validateApiKey(apiKey)) {
            logService.warn("AI_CONFIG_INVALID", "运行时 API Key 验证失败");
            return Result.error("API Key 验证失败，请检查密钥或网络连接");
        }
        apiKeyManager.update(apiKey);
        logService.info("AI_CONFIG", "管理员已更新运行时 API Key");
        return Result.success(currentConfig());
    }

    private AiConfigResponse currentConfig() {
        boolean configured = apiKeyManager.configured();
        return new AiConfigResponse(
                configured,
                configured ? "********" : "",
                configured ? "deepseek" : "local",
                deepSeekClient.model()
        );
    }
}
