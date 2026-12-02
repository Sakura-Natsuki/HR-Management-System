package com.springbootai.mapper;

import com.springbootai.bean.User;

import java.util.List;

public interface UserMapper {
    User findByAccount(String account);

    List<User> selectAll();

    int insertUser(User user);

    int updateUser(User user);

    int deleteUser(int id);
}
