package com.springbootai.bean;

import lombok.Data;

@Data
public class RegisterRequest {
    private String account;
    private String password;
    private String realName;
}
