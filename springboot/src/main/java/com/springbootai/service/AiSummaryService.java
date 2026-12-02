package com.springbootai.service;

import com.springbootai.bean.AttendanceRecord;
import com.springbootai.bean.Department;
import com.springbootai.bean.Employee;
import com.springbootai.bean.SalaryRecord;
import com.springbootai.mapper.AttendanceMapper;
import com.springbootai.mapper.DepartmentMapper;
import com.springbootai.mapper.EmployeeMapper;
import com.springbootai.mapper.SalaryMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AiSummaryService {
    private final EmployeeMapper employeeMapper;
    private final DepartmentMapper departmentMapper;
    private final SalaryMapper salaryMapper;
    private final AttendanceMapper attendanceMapper;
    private final LocalLogService logService;
    private final AiApiKeyManager apiKeyManager;
    private final DeepSeekClient deepSeekClient;

    public AiSummaryService(
            EmployeeMapper employeeMapper,
            DepartmentMapper departmentMapper,
            SalaryMapper salaryMapper,
            AttendanceMapper attendanceMapper,
            LocalLogService logService,
            AiApiKeyManager apiKeyManager,
            DeepSeekClient deepSeekClient) {
        this.employeeMapper = employeeMapper;
        this.departmentMapper = departmentMapper;
        this.salaryMapper = salaryMapper;
        this.attendanceMapper = attendanceMapper;
        this.logService = logService;
        this.apiKeyManager = apiKeyManager;
        this.deepSeekClient = deepSeekClient;
    }

    public String summarize(String extraFocus) {
        List<Employee> employees = employeeMapper.selectList(null);
        List<Department> departments = departmentMapper.selectList(null);
        List<SalaryRecord> salaries = salaryMapper.selectList(null);
        List<AttendanceRecord> attendance = attendanceMapper.selectList(null);
        Map<Long, Department> departmentMap = departments.stream()
                .collect(Collectors.toMap(Department::getId, Function.identity()));
        Map<Long, List<AttendanceRecord>> attendanceMap = attendance.stream()
                .collect(Collectors.groupingBy(AttendanceRecord::getEmployeeId));
        Map<Long, List<SalaryRecord>> salaryMap = salaries.stream()
                .collect(Collectors.groupingBy(SalaryRecord::getEmployeeId));

        StringBuilder data = new StringBuilder();
        data.append("【部门数据】\n");
        for (Department department : departments) {
            long count = employees.stream()
                    .filter(employee -> department.getId().equals(employee.getDepartmentId()))
                    .filter(HrDataUtils::isActive)
                    .count();
            data.append("- 部门：").append(department.getName())
                    .append("；经理：").append(valueOr(department.getManager(), "未设置"))
                    .append("；在职人数：").append(count)
                    .append("；职责：").append(valueOr(department.getDescription(), "未填写"))
                    .append('\n');
        }

        data.append("\n【员工数据】\n");
        for (Employee employee : employees) {
            List<AttendanceRecord> records =
                    attendanceMap.getOrDefault(employee.getId(), List.of());
            long normal = records.stream()
                    .filter(record -> "正常".equals(record.getStatus()))
                    .count();
            long late = records.stream()
                    .filter(record -> "迟到".equals(record.getStatus()))
                    .count();
            BigDecimal overtime = records.stream()
                    .map(record -> HrDataUtils.value(record.getOvertimeHours()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal averageSalary = averageSalary(
                    salaryMap.getOrDefault(employee.getId(), List.of()));
            Department department = departmentMap.get(employee.getDepartmentId());
            data.append("- 工号：").append(employee.getEmployeeNo())
                    .append("；姓名：").append(employee.getName())
                    .append("；部门：").append(department == null ? "未分配" : department.getName())
                    .append("；状态：").append(employee.getStatus())
                    .append("；绩效：").append(employee.getPerformanceScore())
                    .append("；性格：").append(valueOr(employee.getPersonality(), "未填写"))
                    .append("；爱好：").append(valueOr(employee.getHobbies(), "未填写"))
                    .append("；正常出勤：").append(normal)
                    .append("；迟到：").append(late)
                    .append("；加班：").append(overtime)
                    .append("小时；月均实发：").append(averageSalary)
                    .append('\n');
        }

        String systemPrompt = """
                你是企业人力资源数据分析顾问。你必须只依据提供的人事数据作结论，
                不得虚构数据。建议应尊重员工、积极建设团队氛围，不得输出惩罚、裁员、
                降薪或负面点名建议。使用简洁、专业的中文 Markdown 输出。
                """;
        String userPrompt = """
                请分析下面的人事数据，严格包含以下四部分：
                1. 员工积极性概览：结合出勤、迟到、加班、绩效进行整体分析。
                2. 高贡献员工识别：识别最有贡献的一组员工，逐人说明数据依据。
                3. 正面奖励建议：仅提出表彰、培训、项目机会、灵活福利等正面奖励，
                   不得包含任何惩罚性建议。
                4. 部门内与部门间协作建议：结合性格、爱好、部门职责给出具体可执行的交流方式。

                如果数据量有限，请明确说明判断边界，不要夸大结论。

                %s

                人事数据：
                %s
                """.formatted(
                HrDataUtils.hasText(extraFocus)
                        ? "本次额外关注点：" + extraFocus.trim()
                        : "本次没有额外关注点。",
                data
        );
        if (!modelConfigured()) {
            logService.warn("AI_FALLBACK", "未配置 DEEPSEEK_API_KEY，使用本地人事分析引擎");
            return localSummary(employees, departments, attendanceMap, salaryMap, extraFocus, "");
        }

        try {
            String content = deepSeekClient.complete(systemPrompt, userPrompt);
            if (HrDataUtils.hasText(content)) {
                return content;
            }
            logService.warn("AI_FALLBACK", "模型返回空内容，使用本地人事分析引擎");
            return localSummary(
                    employees, departments, attendanceMap, salaryMap, extraFocus,
                    "模型返回为空，已切换至本地分析。"
            );
        } catch (RuntimeException exception) {
            logService.warn("AI_FALLBACK", "模型调用失败，使用本地人事分析引擎："
                    + exception.getClass().getSimpleName());
            return localSummary(
                    employees, departments, attendanceMap, salaryMap, extraFocus,
                    "外部模型暂时不可用，已自动切换至本地分析。"
            );
        }
    }

    private boolean modelConfigured() {
        return apiKeyManager.configured();
    }

    private String localSummary(
            List<Employee> employees,
            List<Department> departments,
            Map<Long, List<AttendanceRecord>> attendanceMap,
            Map<Long, List<SalaryRecord>> salaryMap,
            String extraFocus,
            String modeNotice) {
        List<Employee> activeEmployees = employees.stream()
                .filter(HrDataUtils::isActive)
                .toList();
        Map<Long, Department> departmentMap = departments.stream()
                .collect(Collectors.toMap(Department::getId, Function.identity()));
        Map<Employee, EmployeeAnalysis> analyses = new HashMap<>();
        for (Employee employee : activeEmployees) {
            analyses.put(
                    employee,
                    analyseEmployee(employee, attendanceMap, salaryMap)
            );
        }

        long totalAttendance = analyses.values().stream()
                .mapToLong(EmployeeAnalysis::totalAttendance)
                .sum();
        long normalAttendance = analyses.values().stream()
                .mapToLong(EmployeeAnalysis::normalAttendance)
                .sum();
        BigDecimal attendanceRate = totalAttendance == 0
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(normalAttendance * 100.0 / totalAttendance)
                .setScale(1, RoundingMode.HALF_UP);
        BigDecimal averagePerformance = activeEmployees.isEmpty()
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(activeEmployees.stream()
                        .mapToInt(employee -> employee.getPerformanceScore() == null
                                ? 0 : employee.getPerformanceScore())
                        .average()
                        .orElse(0))
                .setScale(1, RoundingMode.HALF_UP);
        BigDecimal totalOvertime = analyses.values().stream()
                .map(EmployeeAnalysis::overtime)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Map.Entry<Employee, EmployeeAnalysis>> contributors = analyses.entrySet().stream()
                .sorted(Map.Entry.<Employee, EmployeeAnalysis>comparingByValue(
                        Comparator.comparingDouble(EmployeeAnalysis::contributionScore)
                ).reversed())
                .limit(Math.min(3, Math.max(1, activeEmployees.size() / 4)))
                .toList();

        StringBuilder report = new StringBuilder();
        report.append("# 人事数据智能总结\n\n");
        report.append("> ")
                .append(modeNotice == null || modeNotice.isBlank()
                        ? "当前未配置外部模型密钥，以下内容由本地统计引擎根据数据库实时数据生成。"
                        : modeNotice)
                .append('\n');
        if (HrDataUtils.hasText(extraFocus)) {
            report.append("\n**本次关注点：**").append(extraFocus.trim()).append('\n');
        }

        report.append("\n## 1. 员工积极性概览\n\n");
        report.append("- 当前在职及试用员工 ")
                .append(activeEmployees.size())
                .append(" 人，覆盖 ")
                .append(departments.size())
                .append(" 个部门。\n");
        report.append("- 正常出勤率 ")
                .append(attendanceRate)
                .append("%，平均绩效 ")
                .append(averagePerformance)
                .append(" 分，累计加班 ")
                .append(totalOvertime.setScale(1, RoundingMode.HALF_UP))
                .append(" 小时。\n");
        report.append("- ")
                .append(positivityConclusion(attendanceRate, averagePerformance))
                .append('\n');

        report.append("\n## 2. 高贡献员工识别与正向奖励\n\n");
        if (contributors.isEmpty()) {
            report.append("- 当前缺少可分析的在职员工数据，建议先完善员工档案。\n");
        } else {
            for (Map.Entry<Employee, EmployeeAnalysis> entry : contributors) {
                Employee employee = entry.getKey();
                EmployeeAnalysis analysis = entry.getValue();
                Department department = departmentMap.get(employee.getDepartmentId());
                report.append("- **").append(employee.getName()).append("**（")
                        .append(employee.getEmployeeNo()).append("，")
                        .append(department == null ? "未分配部门" : department.getName())
                        .append("）：绩效 ").append(employee.getPerformanceScore())
                        .append(" 分，正常出勤率 ").append(analysis.attendanceRate())
                        .append("%，加班 ").append(analysis.overtime())
                        .append(" 小时。建议给予公开表彰、优先培训机会或弹性福利等正向奖励。\n");
            }
            report.append("- 奖励建议仅采用荣誉、成长机会和福利激励，不包含任何惩罚措施。\n");
        }

        report.append("\n## 3. 部门内协作建议\n\n");
        boolean hasCooperation = false;
        for (Department department : departments) {
            List<Employee> members = activeEmployees.stream()
                    .filter(employee -> department.getId().equals(employee.getDepartmentId()))
                    .toList();
            if (members.size() < 2) {
                continue;
            }
            hasCooperation = true;
            Employee first = members.get(0);
            Employee second = members.get(1);
            report.append("- **").append(department.getName()).append("**：可安排 ")
                    .append(first.getName()).append(" 与 ").append(second.getName())
                    .append(" 结对，围绕“")
                    .append(sharedInterest(first, second))
                    .append("”开展小型分享或协作，发挥 ")
                    .append(valueOr(first.getPersonality(), "各自优势"))
                    .append(" 与 ").append(valueOr(second.getPersonality(), "互补能力"))
                    .append("。\n");
        }
        if (!hasCooperation) {
            report.append("- 当前部门成员较少，建议通过跨部门兴趣小组促进交流。\n");
        }

        report.append("\n## 4. 部门间交流建议\n\n");
        report.append("- 组织“兴趣 + 业务”轻量分享会，例如让 ")
                .append(sampleNames(activeEmployees, 0))
                .append(" 分享 ")
                .append(sampleHobby(activeEmployees, 0))
                .append("，让 ")
                .append(sampleNames(activeEmployees, 1))
                .append(" 分享 ")
                .append(sampleHobby(activeEmployees, 1))
                .append("。\n");
        report.append("- 每月设置一次跨部门协作复盘，优先采用轮值主持和正向反馈，增强部门之间的信息流动。\n");
        report.append("- 对性格偏内向的员工采用书面征集、小范围讨论等方式，让不同沟通风格都能参与。\n");
        report.append("\n> 说明：以上分析只依据当前数据库中的员工、绩效、考勤、性格与爱好数据，适合辅助管理参考。\n");
        return report.toString();
    }

    private EmployeeAnalysis analyseEmployee(
            Employee employee,
            Map<Long, List<AttendanceRecord>> attendanceMap,
            Map<Long, List<SalaryRecord>> salaryMap) {
        List<AttendanceRecord> records = attendanceMap.getOrDefault(employee.getId(), List.of());
        long normal = records.stream()
                .filter(record -> "正常".equals(record.getStatus()))
                .count();
        BigDecimal overtime = records.stream()
                .map(record -> HrDataUtils.value(record.getOvertimeHours()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal rate = records.isEmpty()
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(normal * 100.0 / records.size())
                .setScale(1, RoundingMode.HALF_UP);
        int performance = employee.getPerformanceScore() == null
                ? 0 : employee.getPerformanceScore();
        double score = performance * 0.6
                + rate.doubleValue() * 0.3
                + Math.min(overtime.doubleValue(), 10) * 0.1;
        BigDecimal averageSalary = averageSalary(
                salaryMap.getOrDefault(employee.getId(), List.of()));
        return new EmployeeAnalysis(
                records.size(),
                normal,
                overtime,
                rate,
                averageSalary,
                score
        );
    }

    private String positivityConclusion(BigDecimal attendanceRate, BigDecimal performance) {
        if (attendanceRate.doubleValue() >= 90 && performance.doubleValue() >= 85) {
            return "团队整体投入度较高，出勤稳定且绩效表现良好，可继续保持当前协作节奏。";
        }
        if (attendanceRate.doubleValue() >= 85 || performance.doubleValue() >= 80) {
            return "团队整体状态稳健，仍可通过正向激励和灵活协作进一步提升主动性。";
        }
        return "数据波动较明显，建议先完善考勤记录和绩效评价，再结合反馈持续优化工作安排。";
    }

    private String sharedInterest(Employee first, Employee second) {
        String firstHobbies = valueOr(first.getHobbies(), "工作经验");
        String secondHobbies = valueOr(second.getHobbies(), "专业方法");
        return firstHobbies + "、" + secondHobbies;
    }

    private String sampleNames(List<Employee> employees, int offset) {
        if (employees.isEmpty()) {
            return "员工代表";
        }
        return employees.get(Math.min(offset, employees.size() - 1)).getName();
    }

    private String sampleHobby(List<Employee> employees, int offset) {
        if (employees.isEmpty()) {
            return "专业经验";
        }
        return valueOr(
                employees.get(Math.min(offset, employees.size() - 1)).getHobbies(),
                "工作经验"
        );
    }

    private BigDecimal averageSalary(List<SalaryRecord> records) {
        if (records.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = records.stream()
                .map(HrDataUtils::totalSalary)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return HrDataUtils.average(total, records.size());
    }

    private String valueOr(String value, String fallback) {
        return HrDataUtils.hasText(value) ? value : fallback;
    }

    private record EmployeeAnalysis(
            long totalAttendance,
            long normalAttendance,
            BigDecimal overtime,
            BigDecimal attendanceRate,
            BigDecimal averageSalary,
            double contributionScore) {
    }
}
