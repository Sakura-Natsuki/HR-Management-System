package com.springbootai.controller;

import com.springbootai.bean.Department;
import com.springbootai.bean.JsonResponse;
import com.springbootai.bean.PageResult;
import com.springbootai.service.DepartmentService;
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
@RequestMapping("/departments")
@CrossOrigin
public class DepartmentController {
    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @GetMapping
    public PageResult<Department> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {
        return departmentService.list(pageNum, pageSize, keyword, status);
    }

    @GetMapping("/options")
    public List<Department> options() {
        return departmentService.all();
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return departmentService.stats();
    }

    @PostMapping
    public JsonResponse<?> add(@RequestBody Department department) {
        return departmentService.add(department);
    }

    @PutMapping("/{id}")
    public JsonResponse<?> update(
            @PathVariable Long id,
            @RequestBody Department department) {
        department.setId(id);
        return departmentService.update(department);
    }

    @DeleteMapping("/{id}")
    public JsonResponse<?> delete(@PathVariable Long id) {
        return departmentService.delete(id);
    }
}
