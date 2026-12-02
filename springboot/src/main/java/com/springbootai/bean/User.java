package com.springbootai.bean;

import lombok.Data;

@Data
public class User {
    private int id;
    private String account;
    private String password;
    private String realName;
    private String enterpriseName;
    private int role;
    private String createTime;
    private String updateTime;
    private String avatar;

}
