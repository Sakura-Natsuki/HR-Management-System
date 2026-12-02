package com.springbootai.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.springbootai.bean.JsonResponse;
import com.springbootai.bean.LoginRequest;
import com.springbootai.bean.PageResult;
import com.springbootai.bean.Result;
import com.springbootai.bean.User;
import com.springbootai.mapper.UserMapper;
import com.springbootai.util.PasswordUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService{

    @Autowired
    UserMapper userMapper;

    @Autowired
    AuthService authService;

    @Override
    public JsonResponse<?> login(User user) {
        LoginRequest request = new LoginRequest();
        request.setAccount(user == null ? null : user.getAccount());
        request.setPassword(user == null ? null : user.getPassword());
        return authService.login(request);
    }

    @Override
    public PageResult<User> pageUsers(int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<User> users = userMapper.selectAll();
        users.forEach(item -> item.setPassword(null));
        PageInfo<User> pageInfo = new PageInfo<>(users);
        return new PageResult<>(
                pageInfo.getTotal(),
                pageInfo.getPages(),
                pageInfo.getPageNum(),
                pageInfo.getPageSize(),
                pageInfo.getList()
        );
    }

    @Override
    public JsonResponse<?> addUser(User user) {
        if (user == null || isBlank(user.getAccount())) {
            return Result.error("账号不能为空");
        }
        if (isBlank(user.getPassword())) {
            return Result.error("密码不能为空");
        }
        user.setAccount(user.getAccount().trim());
        user.setPassword(PasswordUtils.sha256(user.getPassword()));

        try {
            int rows = userMapper.insertUser(user);
            user.setPassword(null);
            return rows > 0 ? Result.success(user) : Result.error("添加失败");
        } catch (DataIntegrityViolationException exception) {
            return Result.error("账号已存在");
        }
    }

    @Override
    public JsonResponse<?> updateUser(User user) {
        if (user == null || user.getId() <= 0) {
            return Result.error("人员编号不能为空");
        }
        if (isBlank(user.getAccount())) {
            return Result.error("账号不能为空");
        }
        user.setAccount(user.getAccount().trim());
        if (isBlank(user.getPassword())) {
            user.setPassword(null);
        } else {
            user.setPassword(PasswordUtils.sha256(user.getPassword()));
        }

        try {
            int rows = userMapper.updateUser(user);
            user.setPassword(null);
            return rows > 0 ? Result.success(user) : Result.error("人员不存在");
        } catch (DataIntegrityViolationException exception) {
            return Result.error("账号已存在");
        }
    }

    @Override
    public JsonResponse<?> deleteUser(int id) {
        if (id <= 0) {
            return Result.error("人员编号不能为空");
        }

        int rows = userMapper.deleteUser(id);
        return rows > 0 ? Result.success("删除成功") : Result.error("人员不存在");
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
