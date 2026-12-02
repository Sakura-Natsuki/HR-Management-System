package com.springbootai.service;

import com.springbootai.bean.JsonResponse;
import com.springbootai.bean.PageResult;
import com.springbootai.bean.User;

public interface UserService {
    JsonResponse<?> login(User user);

    PageResult<User> pageUsers(int pageNum, int pageSize);

    JsonResponse<?> addUser(User user);

    JsonResponse<?> updateUser(User user);

    JsonResponse<?> deleteUser(int id);
}
