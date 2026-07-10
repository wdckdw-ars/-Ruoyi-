package com.example.serviceuser.service;

import com.example.serviceuser.entity.SysUser;

import java.util.List;

public interface UserService {

    SysUser login(String username, String password);

    SysUser register(SysUser user);

    SysUser getById(Long id);

    List<SysUser> getAll();

    void update(SysUser user);

    void delete(Long id);
}