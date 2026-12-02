package com.springbootai.controller;

import com.springbootai.bean.Employee;
import com.springbootai.bean.JsonResponse;
import com.springbootai.bean.PageResult;
import com.springbootai.service.EmployeeService;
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
@RequestMapping("/employees")
@CrossOrigin
public class EmployeeController {
    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public PageResult<Employee> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String status) {
        return employeeService.list(pageNum, pageSize, keyword, departmentId, status);
    }

    @GetMapping("/options")
    public List<Employee> options() {
        return employeeService.activeOptions();
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return employeeService.stats();
    }

    @PostMapping
    public JsonResponse<?> add(@RequestBody Employee employee) {
        return employeeService.add(employee);
    }

    @PutMapping("/{id}")
    public JsonResponse<?> update(
            @PathVariable Long id,
            @RequestBody Employee employee) {
        employee.setId(id);
        return employeeService.update(employee);
    }

    @DeleteMapping("/{id}")
    public JsonResponse<?> delete(@PathVariable Long id) {
        return employeeService.delete(id);
    }
}
