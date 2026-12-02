package com.springbootai.controller;

import com.springbootai.bean.AttendanceRecord;
import com.springbootai.bean.JsonResponse;
import com.springbootai.bean.PageResult;
import com.springbootai.service.AttendanceService;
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

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/attendance")
@CrossOrigin
public class AttendanceController {
    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping
    public PageResult<AttendanceRecord> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String attendanceDate,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long departmentId) {
        return attendanceService.list(
                pageNum, pageSize, keyword, attendanceDate, status, departmentId);
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return attendanceService.stats();
    }

    @GetMapping("/overview")
    public List<Map<String, Object>> overview() {
        return attendanceService.overview();
    }

    @GetMapping("/employees/{employeeId}")
    public Map<String, Object> employeeDetail(@PathVariable Long employeeId) {
        return attendanceService.employeeDetail(employeeId);
    }

    @PostMapping
    public JsonResponse<?> add(@RequestBody AttendanceRecord record) {
        return attendanceService.add(record);
    }

    @PutMapping("/{id}")
    public JsonResponse<?> update(
            @PathVariable Long id,
            @RequestBody AttendanceRecord record) {
        record.setId(id);
        return attendanceService.update(record);
    }

    @DeleteMapping("/{id}")
    public JsonResponse<?> delete(@PathVariable Long id) {
        return attendanceService.delete(id);
    }
}
