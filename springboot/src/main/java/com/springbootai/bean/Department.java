package com.springbootai.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("department")
public class Department {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String departmentCode;
    private String name;
    private String manager;
    private String phone;
    private String description;
    private String status;
    private String createTime;
    private String updateTime;

    @TableField(exist = false)
    private Integer employeeCount;

    @TableField(exist = false)
    private BigDecimal averageSalary;
}
