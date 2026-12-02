package com.springbootai.service;

import com.springbootai.bean.Employee;
import com.springbootai.bean.SalaryRecord;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

final class HrDataUtils {
    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private HrDataUtils() {
    }

    static String now() {
        return LocalDateTime.now().format(DATE_TIME_FORMATTER);
    }

    static BigDecimal value(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    static BigDecimal totalSalary(SalaryRecord record) {
        return value(record.getBaseSalary())
                .add(value(record.getBonus()))
                .add(value(record.getAllowance()))
                .subtract(value(record.getSocialSecurity()));
    }

    static BigDecimal average(BigDecimal total, long count) {
        if (count <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return total.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
    }

    static boolean isActive(Employee employee) {
        return "在职".equals(employee.getStatus()) || "试用".equals(employee.getStatus());
    }

    static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
