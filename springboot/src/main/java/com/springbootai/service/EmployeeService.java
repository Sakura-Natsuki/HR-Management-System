package com.springbootai.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.springbootai.bean.AttendanceRecord;
import com.springbootai.bean.Department;
import com.springbootai.bean.Employee;
import com.springbootai.bean.JsonResponse;
import com.springbootai.bean.PageResult;
import com.springbootai.bean.Result;
import com.springbootai.bean.SalaryRecord;
import com.springbootai.mapper.AttendanceMapper;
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
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class EmployeeService {
    private final EmployeeMapper employeeMapper;
    private final DepartmentMapper departmentMapper;
    private final SalaryMapper salaryMapper;
    private final AttendanceMapper attendanceMapper;

    public EmployeeService(
            EmployeeMapper employeeMapper,
            DepartmentMapper departmentMapper,
            SalaryMapper salaryMapper,
            AttendanceMapper attendanceMapper) {
        this.employeeMapper = employeeMapper;
        this.departmentMapper = departmentMapper;
        this.salaryMapper = salaryMapper;
        this.attendanceMapper = attendanceMapper;
    }

    public PageResult<Employee> list(
            int pageNum,
            int pageSize,
            String keyword,
            Long departmentId,
            String status) {
        Page<Employee> page = new Page<>(Math.max(pageNum, 1), Math.min(Math.max(pageSize, 1), 100));
        LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<Employee>()
                .and(HrDataUtils.hasText(keyword), query -> query
                        .like(Employee::getName, keyword)
                        .or()
                        .like(Employee::getEmployeeNo, keyword)
                        .or()
                        .like(Employee::getPersonality, keyword)
                        .or()
                        .like(Employee::getHobbies, keyword))
                .eq(departmentId != null, Employee::getDepartmentId, departmentId)
                .eq(HrDataUtils.hasText(status), Employee::getStatus, status)
                .orderByAsc(Employee::getEmployeeNo);
        employeeMapper.selectPage(page, wrapper);
        enrich(page.getRecords());
        return new PageResult<>(
                page.getTotal(),
                (int) page.getPages(),
                (int) page.getCurrent(),
                (int) page.getSize(),
                page.getRecords()
        );
    }

    public List<Employee> activeOptions() {
        List<Employee> employees = employeeMapper.selectList(
                new LambdaQueryWrapper<Employee>()
                        .in(Employee::getStatus, "在职", "试用")
                        .orderByAsc(Employee::getEmployeeNo)
        );
        enrich(employees);
        return employees;
    }

    public Map<String, Object> stats() {
        List<Employee> employees = employeeMapper.selectList(null);
        List<SalaryRecord> salaries = salaryMapper.selectList(null);
        BigDecimal payroll = salaries.stream()
                .map(HrDataUtils::totalSalary)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> stats = new HashMap<>();
        stats.put("total", employees.size());
        stats.put("active", employees.stream().filter(HrDataUtils::isActive).count());
        stats.put("trial", employees.stream().filter(employee -> "试用".equals(employee.getStatus())).count());
        stats.put("departed", employees.stream().filter(employee -> "离职".equals(employee.getStatus())).count());
        stats.put("averageSalary", HrDataUtils.average(payroll, salaries.size()));
        return stats;
    }

    public JsonResponse<?> add(Employee employee) {
        String error = validate(employee, null);
        if (error != null) {
            return Result.error(error);
        }
        employee.setId(null);
        employee.setStatus(HrDataUtils.hasText(employee.getStatus()) ? employee.getStatus() : "在职");
        employee.setPerformanceScore(employee.getPerformanceScore() == null
                ? 80 : Math.max(0, Math.min(100, employee.getPerformanceScore())));
        employee.setCreateTime(HrDataUtils.now());
        employee.setUpdateTime(employee.getCreateTime());
        try {
            return employeeMapper.insert(employee) > 0
                    ? Result.success(employee)
                    : Result.error("员工添加失败");
        } catch (DataIntegrityViolationException exception) {
            return Result.error("工号已存在");
        }
    }

    public JsonResponse<?> update(Employee employee) {
        if (employee == null || employee.getId() == null || employee.getId() <= 0) {
            return Result.error("员工编号不能为空");
        }
        if (employeeMapper.selectById(employee.getId()) == null) {
            return Result.error("员工不存在");
        }
        String error = validate(employee, employee.getId());
        if (error != null) {
            return Result.error(error);
        }
        employee.setStatus(HrDataUtils.hasText(employee.getStatus())
                ? employee.getStatus() : "在职");
        if (employee.getPerformanceScore() == null) {
            employee.setPerformanceScore(80);
        }
        employee.setPerformanceScore(Math.max(0, Math.min(100, employee.getPerformanceScore())));
        employee.setUpdateTime(HrDataUtils.now());
        try {
            return employeeMapper.updateById(employee) > 0
                    ? Result.success(employee)
                    : Result.error("员工信息未发生变化");
        } catch (DataIntegrityViolationException exception) {
            return Result.error("工号已存在");
        }
    }

    @Transactional
    public JsonResponse<?> delete(Long id) {
        if (id == null || id <= 0) {
            return Result.error("员工编号不能为空");
        }
        salaryMapper.delete(new LambdaQueryWrapper<SalaryRecord>()
                .eq(SalaryRecord::getEmployeeId, id));
        attendanceMapper.delete(new LambdaQueryWrapper<AttendanceRecord>()
                .eq(AttendanceRecord::getEmployeeId, id));
        return employeeMapper.deleteById(id) > 0
                ? Result.success("删除成功")
                : Result.error("员工不存在");
    }

    private String validate(Employee employee, Long id) {
        if (employee == null || !HrDataUtils.hasText(employee.getEmployeeNo())) {
            return "工号不能为空";
        }
        if (!HrDataUtils.hasText(employee.getName())) {
            return "姓名不能为空";
        }
        if (employee.getDepartmentId() == null
                || departmentMapper.selectById(employee.getDepartmentId()) == null) {
            return "请选择有效的所属部门";
        }
        if (employee.getAge() != null && (employee.getAge() < 16 || employee.getAge() > 70)) {
            return "年龄应在 16 至 70 岁之间";
        }
        employee.setEmployeeNo(employee.getEmployeeNo().trim());
        employee.setName(employee.getName().trim());
        if (!HrDataUtils.hasText(employee.getHireDate())) {
            employee.setHireDate(null);
        }
        long duplicate = employeeMapper.selectCount(new LambdaQueryWrapper<Employee>()
                .eq(Employee::getEmployeeNo, employee.getEmployeeNo())
                .ne(id != null, Employee::getId, id));
        return duplicate > 0 ? "工号已存在" : null;
    }

    private void enrich(List<Employee> employees) {
        if (employees.isEmpty()) {
            return;
        }
        Map<Long, Department> departments = departmentMapper.selectList(null).stream()
                .collect(Collectors.toMap(Department::getId, Function.identity()));
        employees.forEach(employee -> {
            Department department = departments.get(employee.getDepartmentId());
            employee.setDepartmentName(department == null ? "未分配" : department.getName());
        });
    }
}
