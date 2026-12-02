package com.springbootai.controller;

import com.springbootai.bean.JsonResponse;
import com.springbootai.bean.PageResult;
import com.springbootai.bean.SalaryRecord;
import com.springbootai.service.SalaryService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/salaries")
@CrossOrigin
public class SalaryController {
    private final SalaryService salaryService;

    public SalaryController(SalaryService salaryService) {
        this.salaryService = salaryService;
    }

    @GetMapping
    public PageResult<SalaryRecord> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String payMonth,
            @RequestParam(required = false) String status) {
        return salaryService.list(pageNum, pageSize, keyword, payMonth, status);
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return salaryService.stats();
    }

    @PostMapping
    public JsonResponse<?> add(@RequestBody SalaryRecord record) {
        return salaryService.add(record);
    }

    @PutMapping("/{id}")
    public JsonResponse<?> update(
            @PathVariable Long id,
            @RequestBody SalaryRecord record) {
        record.setId(id);
        return salaryService.update(record);
    }

    @DeleteMapping("/{id}")
    public JsonResponse<?> delete(@PathVariable Long id) {
        return salaryService.delete(id);
    }
}
