package com.springbootai;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
/* SpringBoot启动类核心注解 */
@SpringBootApplication(scanBasePackages = "com.springbootai")
@MapperScan("com.springbootai.mapper")
public class App {
    public static void main(String[] args) {
        SpringApplication.run(App.class);
    }
}
