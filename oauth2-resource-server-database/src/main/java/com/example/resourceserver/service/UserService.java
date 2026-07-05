package com.example.resourceserver.service;

import com.example.resourceserver.entity.SysUser;
import com.example.resourceserver.mapper.UserMapper;
import org.springframework.stereotype.Service;



@Service
public class UserService {

    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }


    /**
     * 根据用户名查询 scope
     * @param username 用户名
     * @return 对应的 scope 值，用户不存在返回 null
     */


    public String getUserScope(String username) {
        return userMapper.selectScopeByUsername(username);
    }

    public SysUser getById(Long id){
        return userMapper.selectById(id);

    }
}

