package com.springbootai.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.springbootai.bean.AttendanceRecord;
import com.springbootai.bean.Department;
import com.springbootai.bean.Employee;
import com.springbootai.bean.JsonResponse;
import com.springbootai.bean.PageResult;
import com.springbootai.bean.Result;
import com.springbootai.mapper.AttendanceMapper;
import com.springbootai.mapper.DepartmentMapper;
import com.springbootai.mapper.EmployeeMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AttendanceService {
    private final AttendanceMapper attendanceMapper;
    private final EmployeeMapper employeeMapper;
    private final DepartmentMapper departmentMapper;

    public AttendanceService(
            AttendanceMapper attendanceMapper,
            EmployeeMapper employeeMapper,
            DepartmentMapper departmentMapper) {
        this.attendanceMapper = attendanceMapper;
        this.employeeMapper = employeeMapper;
        this.departmentMapper = departmentMapper;
    }

    public PageResult<AttendanceRecord> list(
            int pageNum,
            int pageSize,
            String keyword,
            String attendanceDate,
            String status,
            Long departmentId) {
        Page<AttendanceRecord> page = new Page<>(
                Math.max(pageNum, 1),
                Math.min(Math.max(pageSize, 1), 100)
        );
        LambdaQueryWrapper<AttendanceRecord> wrapper = new LambdaQueryWrapper<AttendanceRecord>()
                .eq(HrDataUtils.hasText(attendanceDate),
                        AttendanceRecord::getAttendanceDate, attendanceDate)
                .eq(HrDataUtils.hasText(status), AttendanceRecord::getStatus, status)
                .orderByDesc(AttendanceRecord::getAttendanceDate)
                .orderByDesc(AttendanceRecord::getId);

        if (HrDataUtils.hasText(keyword) || departmentId != null) {
            List<Long> employeeIds = matchingEmployeeIds(keyword, departmentId);
            if (employeeIds.isEmpty()) {
                wrapper.eq(AttendanceRecord::getId, -1L);
            } else {
                wrapper.in(AttendanceRecord::getEmployeeId, employeeIds);
            }
        }
        attendanceMapper.selectPage(page, wrapper);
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
        List<AttendanceRecord> records = attendanceMapper.selectList(null);
        long normalCount = records.stream()
                .filter(record -> "正常".equals(record.getStatus()))
                .count();
        BigDecimal overtime = records.stream()
                .map(record -> HrDataUtils.value(record.getOvertimeHours()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRecords", records.size());
        stats.put("normalCount", normalCount);
        stats.put("abnormalCount", records.size() - normalCount);
        stats.put("overtimeHours", overtime.setScale(1, RoundingMode.HALF_UP));
        stats.put("employeeCount", employeeMapper.selectCount(
                new LambdaQueryWrapper<Employee>().in(Employee::getStatus, "在职", "试用")
        ));
        return stats;
    }

    public List<Map<String, Object>> overview() {
        List<Employee> employees = employeeMapper.selectList(
                new LambdaQueryWrapper<Employee>()
                        .in(Employee::getStatus, "在职", "试用")
                        .orderByAsc(Employee::getEmployeeNo)
        );
        List<AttendanceRecord> records = attendanceMapper.selectList(null);
        Map<Long, Department> departments = departmentMapper.selectList(null).stream()
                .collect(Collectors.toMap(Department::getId, Function.identity()));
        Map<Long, List<AttendanceRecord>> recordsByEmployee = records.stream()
                .collect(Collectors.groupingBy(AttendanceRecord::getEmployeeId));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Employee employee : employees) {
            List<AttendanceRecord> employeeRecords =
                    recordsByEmployee.getOrDefault(employee.getId(), List.of());
            long normalCount = employeeRecords.stream()
                    .filter(record -> "正常".equals(record.getStatus()))
                    .count();
            long lateCount = employeeRecords.stream()
                    .filter(record -> "迟到".equals(record.getStatus()))
                    .count();
            Map<String, Object> item = new HashMap<>();
            item.put("employeeId", employee.getId());
            item.put("employeeNo", employee.getEmployeeNo());
            item.put("name", employee.getName());
            Department department = departments.get(employee.getDepartmentId());
            item.put("departmentName", department == null ? "未分配" : department.getName());
            item.put("totalRecords", employeeRecords.size());
            item.put("normalCount", normalCount);
            item.put("abnormalCount", employeeRecords.size() - normalCount);
            item.put("lateCount", lateCount);
            item.put("attendanceRate", employeeRecords.isEmpty()
                    ? BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP)
                    : BigDecimal.valueOf(normalCount * 100.0 / employeeRecords.size())
                    .setScale(1, RoundingMode.HALF_UP));
            result.add(item);
        }
        return result;
    }

    public Map<String, Object> employeeDetail(Long employeeId) {
        Employee employee = employeeMapper.selectById(employeeId);
        if (employee == null) {
            return Map.of("records", List.of(), "summary", Map.of());
        }
        List<AttendanceRecord> records = attendanceMapper.selectList(
                new LambdaQueryWrapper<AttendanceRecord>()
                        .eq(AttendanceRecord::getEmployeeId, employeeId)
                        .orderByDesc(AttendanceRecord::getAttendanceDate)
        );
        enrich(records);
        long normalCount = records.stream()
                .filter(record -> "正常".equals(record.getStatus()))
                .count();
        BigDecimal attendanceRate = records.isEmpty()
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(normalCount * 100.0 / records.size())
                .setScale(1, RoundingMode.HALF_UP);
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalRecords", records.size());
        summary.put("normalCount", normalCount);
        summary.put("abnormalCount", records.size() - normalCount);
        summary.put("attendanceRate", attendanceRate);
        return Map.of("records", records, "summary", summary);
    }

    public JsonResponse<?> add(AttendanceRecord record) {
        String error = validate(record, null);
        if (error != null) {
            return Result.error(error);
        }
        record.setId(null);
        applyDefaults(record);
        record.setCreateTime(HrDataUtils.now());
        record.setUpdateTime(record.getCreateTime());
        long duplicate = attendanceMapper.selectCount(new LambdaQueryWrapper<AttendanceRecord>()
                .eq(AttendanceRecord::getEmployeeId, record.getEmployeeId())
                .eq(AttendanceRecord::getAttendanceDate, record.getAttendanceDate()));
        if (duplicate > 0) {
            return Result.error("该员工当天已有考勤记录");
        }
        return attendanceMapper.insert(record) > 0
                ? Result.success(record)
                : Result.error("考勤记录添加失败");
    }

    public JsonResponse<?> update(AttendanceRecord record) {
        if (record == null || record.getId() == null || record.getId() <= 0) {
            return Result.error("考勤记录编号不能为空");
        }
        if (attendanceMapper.selectById(record.getId()) == null) {
            return Result.error("考勤记录不存在");
        }
        String error = validate(record, record.getId());
        if (error != null) {
            return Result.error(error);
        }
        applyDefaults(record);
        record.setUpdateTime(HrDataUtils.now());
        return attendanceMapper.updateById(record) > 0
                ? Result.success(record)
                : Result.error("考勤信息未发生变化");
    }

    public JsonResponse<?> delete(Long id) {
        if (id == null || id <= 0) {
            return Result.error("考勤记录编号不能为空");
        }
        return attendanceMapper.deleteById(id) > 0
                ? Result.success("删除成功")
                : Result.error("考勤记录不存在");
    }

    private String validate(AttendanceRecord record, Long id) {
        if (record == null || record.getEmployeeId() == null) {
            return "请选择员工";
        }
        if (employeeMapper.selectById(record.getEmployeeId()) == null) {
            return "员工不存在";
        }
        if (!HrDataUtils.hasText(record.getAttendanceDate())) {
            return "考勤日期不能为空";
        }
        long duplicate = attendanceMapper.selectCount(new LambdaQueryWrapper<AttendanceRecord>()
                .eq(AttendanceRecord::getEmployeeId, record.getEmployeeId())
                .eq(AttendanceRecord::getAttendanceDate, record.getAttendanceDate())
                .ne(id != null, AttendanceRecord::getId, id));
        return duplicate > 0 ? "该员工当天已有考勤记录" : null;
    }

    private void applyDefaults(AttendanceRecord record) {
        record.setStatus(HrDataUtils.hasText(record.getStatus()) ? record.getStatus() : "正常");
        record.setOvertimeHours(HrDataUtils.value(record.getOvertimeHours()));
        record.setCheckIn(HrDataUtils.hasText(record.getCheckIn()) ? record.getCheckIn() : null);
        record.setCheckOut(HrDataUtils.hasText(record.getCheckOut()) ? record.getCheckOut() : null);
        record.setRemark(record.getRemark() == null ? "" : record.getRemark());
    }

    private List<Long> matchingEmployeeIds(String keyword, Long departmentId) {
        return employeeMapper.selectList(new LambdaQueryWrapper<Employee>()
                        .and(HrDataUtils.hasText(keyword), query -> query
                                .like(Employee::getName, keyword)
                                .or()
                                .like(Employee::getEmployeeNo, keyword))
                        .eq(departmentId != null, Employee::getDepartmentId, departmentId))
                .stream()
                .map(Employee::getId)
                .toList();
    }

    private void enrich(List<AttendanceRecord> records) {
        if (records.isEmpty()) {
            return;
        }
        Map<Long, Employee> employees = employeeMapper.selectList(null).stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));
        Map<Long, Department> departments = departmentMapper.selectList(null).stream()
                .collect(Collectors.toMap(Department::getId, Function.identity()));
        records.forEach(record -> {
            Employee employee = employees.get(record.getEmployeeId());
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
