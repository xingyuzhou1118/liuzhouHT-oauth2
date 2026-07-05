package com.example.resourceserver.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 用户实体类
 */
@Data
@TableName("sys_user")
public class SysUser {

    private Long id;
    private String username;
    private String dept;
    private String avatar;
    private String role;
    private String password;
    private String  scope;
}

