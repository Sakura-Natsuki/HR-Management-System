package com.springbootai.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("salary_record")
public class SalaryRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long employeeId;
    private BigDecimal baseSalary;
    private BigDecimal bonus;
    private BigDecimal allowance;
    private BigDecimal socialSecurity;
    private String payMonth;
    private String payDate;
    private String status;
    private String remark;
    private String createTime;
    private String updateTime;

    @TableField(exist = false)
    private BigDecimal totalSalary;

    @TableField(exist = false)
    private String employeeName;

    @TableField(exist = false)
    private String employeeNo;

    @TableField(exist = false)
    private String departmentName;
}
