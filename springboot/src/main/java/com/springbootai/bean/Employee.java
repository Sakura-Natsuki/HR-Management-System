package com.springbootai.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("employee")
public class Employee {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String employeeNo;
    private String name;
    private String gender;
    private Integer age;
    private String status;
    private Long departmentId;
    private Integer performanceScore;
    private String personality;
    private String hobbies;
    private String phone;
    private String email;
    private String hireDate;
    private String createTime;
    private String updateTime;

    @TableField(exist = false)
    private String departmentName;
}
