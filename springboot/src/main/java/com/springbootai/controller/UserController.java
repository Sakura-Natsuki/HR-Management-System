package com.springbootai.controller;

import com.springbootai.bean.JsonResponse;
import com.springbootai.bean.LoginRequest;
import com.springbootai.bean.User;
import com.springbootai.service.AuthService;
import com.springbootai.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
/* 处理跨域 */
@CrossOrigin
public class UserController {
    @Autowired
    UserService userService;
    @Autowired
    AuthService authService;

    /* 登录的后端接口 */
    @GetMapping("/login")
    public JsonResponse<?> login(User user){
        LoginRequest request = new LoginRequest();
        request.setAccount(user == null ? null : user.getAccount());
        request.setPassword(user == null ? null : user.getPassword());
        return authService.login(request);
    }

    @PostMapping("/add")
    public JsonResponse<?> add(@RequestBody User user) {
        return userService.addUser(user);
    }

    @PutMapping("/update")
    public JsonResponse<?> update(@RequestBody User user) {
        return userService.updateUser(user);
    }

    @DeleteMapping("/delete/{id}")
    public JsonResponse<?> delete(@PathVariable int id) {
        return userService.deleteUser(id);
    }
}
