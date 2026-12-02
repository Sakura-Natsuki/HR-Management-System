package com.springbootai.controller;

import com.springbootai.bean.PageResult;
import com.springbootai.bean.User;
import com.springbootai.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/page")
@CrossOrigin
public class PageController {
    @Autowired
    UserService userService;

    @GetMapping("/list")
    public PageResult<User> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return userService.pageUsers(pageNum, pageSize);
    }
}
