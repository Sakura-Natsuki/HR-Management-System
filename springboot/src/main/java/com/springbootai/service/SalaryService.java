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

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SalaryService {
    private final SalaryMapper salaryMapper;
    private final EmployeeMapper employeeMapper;
    private final DepartmentMapper departmentMapper;

    public SalaryService(
            SalaryMapper salaryMapper,
            EmployeeMapper employeeMapper,
            DepartmentMapper departmentMapper) {
        this.salaryMapper = salaryMapper;
        this.employeeMapper = employeeMapper;
        this.departmentMapper = departmentMapper;
    }

    public PageResult<SalaryRecord> list(
            int pageNum,
            int pageSize,
            String keyword,
            String payMonth,
            String status) {
        Page<SalaryRecord> page = new Page<>(
                Math.max(pageNum, 1),
                Math.min(Math.max(pageSize, 1), 100)
        );
        LambdaQueryWrapper<SalaryRecord> wrapper = new LambdaQueryWrapper<SalaryRecord>()
                .eq(HrDataUtils.hasText(payMonth), SalaryRecord::getPayMonth, payMonth)
                .eq(HrDataUtils.hasText(status), SalaryRecord::getStatus, status)
                .orderByDesc(SalaryRecord::getPayMonth)
                .orderByDesc(SalaryRecord::getId);

        if (HrDataUtils.hasText(keyword)) {
            List<Long> employeeIds = matchingEmployeeIds(keyword);
            if (employeeIds.isEmpty()) {
                wrapper.eq(SalaryRecord::getId, -1L);
            } else {
                wrapper.in(SalaryRecord::getEmployeeId, employeeIds);
            }
        }
        salaryMapper.selectPage(page, wrapper);
        enrich(page.getRecords());
        return new PageResult<>(
                page.getTotal(),
                (int) page.getPages(),
                (int) page.getCurrent(),
                (int) page.getSize(),
                page.getRecords()
        );
    }

    public Map<String, Object> stats() {
        List<SalaryRecord> salaries = salaryMapper.selectList(null);
        BigDecimal totalPayroll = salaries.stream()
                .map(HrDataUtils::totalSalary)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRecords", salaries.size());
        stats.put("totalPayroll", totalPayroll);
        stats.put("averageSalary", HrDataUtils.average(totalPayroll, salaries.size()));
        stats.put("paidCount", salaries.stream()
                .filter(record -> "已发放".equals(record.getStatus()))
                .count());
        stats.put("pendingCount", salaries.stream()
                .filter(record -> !"已发放".equals(record.getStatus()))
                .count());
        return stats;
    }

    public JsonResponse<?> add(SalaryRecord record) {
        String error = validate(record, null);
        if (error != null) {
            return Result.error(error);
        }
        record.setId(null);
        applyDefaults(record);
        record.setCreateTime(HrDataUtils.now());
        record.setUpdateTime(record.getCreateTime());
        try {
            return salaryMapper.insert(record) > 0
                    ? Result.success(record)
                    : Result.error("薪资记录添加失败");
        } catch (DataIntegrityViolationException exception) {
            return Result.error("该员工在此月份已有薪资记录");
        }
    }

    public JsonResponse<?> update(SalaryRecord record) {
        if (record == null || record.getId() == null || record.getId() <= 0) {
            return Result.error("薪资记录编号不能为空");
        }
        if (salaryMapper.selectById(record.getId()) == null) {
            return Result.error("薪资记录不存在");
        }
        String error = validate(record, record.getId());
        if (error != null) {
            return Result.error(error);
        }
        applyDefaults(record);
        record.setUpdateTime(HrDataUtils.now());
        try {
            return salaryMapper.updateById(record) > 0
                    ? Result.success(record)
                    : Result.error("薪资信息未发生变化");
        } catch (DataIntegrityViolationException exception) {
            return Result.error("该员工在此月份已有薪资记录");
        }
    }

    public JsonResponse<?> delete(Long id) {
        if (id == null || id <= 0) {
            return Result.error("薪资记录编号不能为空");
        }
        return salaryMapper.deleteById(id) > 0
                ? Result.success("删除成功")
                : Result.error("薪资记录不存在");
    }

    private String validate(SalaryRecord record, Long id) {
        if (record == null || record.getEmployeeId() == null) {
            return "请选择员工";
        }
        if (employeeMapper.selectById(record.getEmployeeId()) == null) {
            return "员工不存在";
        }
        if (!HrDataUtils.hasText(record.getPayMonth())) {
            return "薪资月份不能为空";
        }
        long duplicate = salaryMapper.selectCount(new LambdaQueryWrapper<SalaryRecord>()
                .eq(SalaryRecord::getEmployeeId, record.getEmployeeId())
                .eq(SalaryRecord::getPayMonth, record.getPayMonth())
                .ne(id != null, SalaryRecord::getId, id));
        return duplicate > 0 ? "该员工在此月份已有薪资记录" : null;
    }

    private void applyDefaults(SalaryRecord record) {
        record.setBaseSalary(HrDataUtils.value(record.getBaseSalary()));
        record.setBonus(HrDataUtils.value(record.getBonus()));
        record.setAllowance(HrDataUtils.value(record.getAllowance()));
        record.setSocialSecurity(HrDataUtils.value(record.getSocialSecurity()));
        record.setStatus(HrDataUtils.hasText(record.getStatus()) ? record.getStatus() : "待发放");
        record.setPayDate(HrDataUtils.hasText(record.getPayDate()) ? record.getPayDate() : null);
        record.setTotalSalary(HrDataUtils.totalSalary(record));
    }

    private List<Long> matchingEmployeeIds(String keyword) {
        return employeeMapper.selectList(new LambdaQueryWrapper<Employee>()
                        .like(Employee::getName, keyword)
                        .or()
                        .like(Employee::getEmployeeNo, keyword))
                .stream()
                .map(Employee::getId)
                .toList();
    }

    private void enrich(List<SalaryRecord> records) {
        if (records.isEmpty()) {
            return;
        }
        Map<Long, Employee> employees = employeeMapper.selectList(null).stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));
        Map<Long, Department> departments = departmentMapper.selectList(null).stream()
                .collect(Collectors.toMap(Department::getId, Function.identity()));
        records.forEach(record -> {
            Employee employee = employees.get(record.getEmployeeId());
            record.setTotalSalary(HrDataUtils.totalSalary(record));
            if (employee == null) {
                record.setEmployeeName("未知员工");
                record.setEmployeeNo("-");
                record.setDepartmentName("未分配");
                return;
            }
            record.setEmployeeName(employee.getName());
            record.setEmployeeNo(employee.getEmployeeNo());
            Department department = departments.get(employee.getDepartmentId());
            record.setDepartmentName(department == null ? "未分配" : department.getName());
        });
    }
}
