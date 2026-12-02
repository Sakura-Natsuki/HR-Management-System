package com.springbootai.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.springbootai.bean.Department;
import com.springbootai.bean.Employee;
import com.springbootai.bean.JsonResponse;
import com.springbootai.bean.PageResult;
import com.springbootai.bean.Result;
import com.springbootai.bean.SalaryRecord;
import com.springbootai.mapper.DepartmentMapper;
import com.springbootai.mapper.EmployeeMapper;
import com.springbootai.mapper.SalaryMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DepartmentService {
    private final DepartmentMapper departmentMapper;
    private final EmployeeMapper employeeMapper;
    private final SalaryMapper salaryMapper;

    public DepartmentService(
            DepartmentMapper departmentMapper,
            EmployeeMapper employeeMapper,
            SalaryMapper salaryMapper) {
        this.departmentMapper = departmentMapper;
        this.employeeMapper = employeeMapper;
        this.salaryMapper = salaryMapper;
    }

    public PageResult<Department> list(int pageNum, int pageSize, String keyword, String status) {
        Page<Department> page = new Page<>(Math.max(pageNum, 1), Math.min(Math.max(pageSize, 1), 100));
        LambdaQueryWrapper<Department> wrapper = new LambdaQueryWrapper<Department>()
                .and(HrDataUtils.hasText(keyword), query -> query
                        .like(Department::getName, keyword)
                        .or()
                        .like(Department::getDepartmentCode, keyword)
                        .or()
                        .like(Department::getManager, keyword))
                .eq(HrDataUtils.hasText(status), Department::getStatus, status)
                .orderByAsc(Department::getDepartmentCode);
        departmentMapper.selectPage(page, wrapper);
        enrich(page.getRecords());
        return new PageResult<>(
                page.getTotal(),
                (int) page.getPages(),
                (int) page.getCurrent(),
                (int) page.getSize(),
                page.getRecords()
        );
    }

    public List<Department> all() {
        List<Department> departments = departmentMapper.selectList(
                new LambdaQueryWrapper<Department>()
                        .orderByAsc(Department::getDepartmentCode)
        );
        enrich(departments);
        return departments;
    }

    public Map<String, Object> stats() {
        List<Department> departments = all();
        List<Employee> employees = employeeMapper.selectList(null);
        List<SalaryRecord> salaries = salaryMapper.selectList(null);
        Map<Long, Employee> employeeMap = employees.stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));

        long activeEmployees = employees.stream().filter(HrDataUtils::isActive).count();
        long managerCount = departments.stream()
                .filter(department -> HrDataUtils.hasText(department.getManager()))
                .count();
        BigDecimal payroll = salaries.stream()
                .filter(salary -> employeeMap.containsKey(salary.getEmployeeId()))
                .map(HrDataUtils::totalSalary)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> stats = new HashMap<>();
        stats.put("total", departments.size());
        stats.put("activeDepartments", departments.stream()
                .filter(department -> !"停用".equals(department.getStatus()))
                .count());
        stats.put("managerCount", managerCount);
        stats.put("employeeCount", activeEmployees);
        stats.put("averageSalary", HrDataUtils.average(payroll, salaries.size()));
        return stats;
    }

    public JsonResponse<?> add(Department department) {
        String error = validate(department, null);
        if (error != null) {
            return Result.error(error);
        }
        department.setId(null);
        department.setStatus(HrDataUtils.hasText(department.getStatus()) ? department.getStatus() : "启用");
        department.setCreateTime(HrDataUtils.now());
        department.setUpdateTime(department.getCreateTime());
        try {
            return departmentMapper.insert(department) > 0
                    ? Result.success(department)
                    : Result.error("部门添加失败");
        } catch (DataIntegrityViolationException exception) {
            return Result.error("部门编码或名称已存在");
        }
    }

    public JsonResponse<?> update(Department department) {
        if (department.getId() == null || department.getId() <= 0) {
            return Result.error("部门编号不能为空");
        }
        if (departmentMapper.selectById(department.getId()) == null) {
            return Result.error("部门不存在");
        }
        String error = validate(department, department.getId());
        if (error != null) {
            return Result.error(error);
        }
        department.setUpdateTime(HrDataUtils.now());
        try {
            return departmentMapper.updateById(department) > 0
                    ? Result.success(department)
                    : Result.error("部门信息未发生变化");
        } catch (DataIntegrityViolationException exception) {
            return Result.error("部门编码或名称已存在");
        }
    }

    @Transactional
    public JsonResponse<?> delete(Long id) {
        if (id == null || id <= 0) {
            return Result.error("部门编号不能为空");
        }
        Long employeeCount = employeeMapper.selectCount(
                new LambdaQueryWrapper<Employee>().eq(Employee::getDepartmentId, id)
        );
        if (employeeCount > 0) {
            return Result.error("该部门下仍有员工，请先调整员工所属部门");
        }
        return departmentMapper.deleteById(id) > 0
                ? Result.success("删除成功")
                : Result.error("部门不存在");
    }

    private String validate(Department department, Long id) {
        if (department == null || !HrDataUtils.hasText(department.getName())) {
            return "部门名称不能为空";
        }
        if (!HrDataUtils.hasText(department.getDepartmentCode())) {
            return "部门编码不能为空";
        }
        department.setName(department.getName().trim());
        department.setDepartmentCode(department.getDepartmentCode().trim());
        long sameCode = departmentMapper.selectCount(new LambdaQueryWrapper<Department>()
                .eq(Department::getDepartmentCode, department.getDepartmentCode())
                .ne(id != null, Department::getId, id));
        if (sameCode > 0) {
            return "部门编码已存在";
        }
        long sameName = departmentMapper.selectCount(new LambdaQueryWrapper<Department>()
                .eq(Department::getName, department.getName())
                .ne(id != null, Department::getId, id));
        return sameName > 0 ? "部门名称已存在" : null;
    }

    private void enrich(List<Department> departments) {
        if (departments.isEmpty()) {
            return;
        }
        List<Employee> employees = employeeMapper.selectList(null);
        List<SalaryRecord> salaries = salaryMapper.selectList(null);
        Set<Long> activeEmployeeIds = employees.stream()
                .filter(HrDataUtils::isActive)
                .map(Employee::getId)
                .collect(Collectors.toSet());
        Map<Long, Long> departmentIdByEmployee = employees.stream()
                .collect(Collectors.toMap(Employee::getId, Employee::getDepartmentId));

        for (Department department : departments) {
            long employeeCount = employees.stream()
                    .filter(HrDataUtils::isActive)
                    .filter(employee -> department.getId().equals(employee.getDepartmentId()))
                    .count();
            List<BigDecimal> departmentSalaries = salaries.stream()
                    .filter(salary -> activeEmployeeIds.contains(salary.getEmployeeId()))
                    .filter(salary -> department.getId().equals(
                            departmentIdByEmployee.get(salary.getEmployeeId())))
                    .map(HrDataUtils::totalSalary)
                    .toList();
            BigDecimal total = departmentSalaries.stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            department.setEmployeeCount((int) employeeCount);
            department.setAverageSalary(HrDataUtils.average(total, departmentSalaries.size()));
        }
    }
}
