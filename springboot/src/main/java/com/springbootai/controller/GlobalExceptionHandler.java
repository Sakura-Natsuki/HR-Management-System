package com.springbootai.controller;

import com.springbootai.bean.JsonResponse;
import com.springbootai.bean.Result;
import com.springbootai.service.LocalLogService;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private final LocalLogService logService;

    public GlobalExceptionHandler(LocalLogService logService) {
        this.logService = logService;
    }

    @ExceptionHandler(Exception.class)
    public JsonResponse<?> handleException(Exception exception) {
        logService.error("SYSTEM_ERROR", "未处理异常：" + exception.getClass().getSimpleName());
        return Result.error("操作失败，请稍后重试");
    }
}
