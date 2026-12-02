package com.springbootai.config;

import com.springbootai.service.LocalLogService;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class StartupLogger {
    private final LocalLogService logService;

    public StartupLogger(LocalLogService logService) {
        this.logService = logService;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void logStartup() {
        logService.info("SYSTEM_START", "人事管理系统后端启动成功");
    }
}
