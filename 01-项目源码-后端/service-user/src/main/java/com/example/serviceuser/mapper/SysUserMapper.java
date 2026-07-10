package com.example.serviceuser.mapper;

import com.example.serviceuser.entity.SysUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    @Select("SELECT * FROM sys_user WHERE username = #{username} AND deleted = 0")
    SysUser findByUsername(@Param("username") String username);

    @Select("SELECT * FROM sys_user WHERE deleted = 0 ORDER BY id ASC")
    List<SysUser> findAllOrderByCreatedTime();
}