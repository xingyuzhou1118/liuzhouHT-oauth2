package com.example.resourceserver.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.resourceserver.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapper<SysUser> {
    @Select("SELECT scope FROM sys_user WHERE username = #{username}")
    String selectScopeByUsername(String username);
}