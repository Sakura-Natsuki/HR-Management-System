package com.springbootai.controller;

import com.springbootai.bean.LogEntry;
import com.springbootai.service.LocalLogService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/logs")
@CrossOrigin
public class LogController {
    private final LocalLogService logService;

    public LogController(LocalLogService logService) {
        this.logService = logService;
    }

    @GetMapping("/login")
    public List<LogEntry> loginLogs(@RequestParam(defaultValue = "10") int limit) {
        return logService.recentLoginLogs(limit);
    }
}
