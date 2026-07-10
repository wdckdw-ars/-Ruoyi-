package com.example.serviceuser.service.impl;

import com.example.serviceuser.entity.SysUser;
import com.example.serviceuser.mapper.SysUserMapper;
import com.example.serviceuser.service.UserService;
import com.example.common.exception.BusinessException;
import com.example.common.result.ResultCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public SysUser login(String username, String password) {
        logger.info("Login attempt for username: {}", username);
        SysUser user = userMapper.findByUsername(username);
        
        if (user == null) {
            logger.warn("User not found: {}", username);
            throw new BusinessException(ResultCode.USER_NOT_EXIST.getCode(), ResultCode.USER_NOT_EXIST.getMessage());
        }
        
        if (user.getStatus() != null && user.getStatus() == 0) {
            logger.warn("User is disabled: {}", username);
            throw new BusinessException(ResultCode.USER_DISABLED.getCode(), ResultCode.USER_DISABLED.getMessage());
        }
        
        String storedPassword = user.getPassword();
        
        if (storedPassword == null || storedPassword.isEmpty()) {
            logger.warn("Password not set for user: {}", username);
            throw new BusinessException(ResultCode.USER_PASSWORD_ERROR.getCode(), "密码未设置");
        }
        
        boolean passwordMatch;
        if (storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$") || storedPassword.startsWith("$2y$")) {
            passwordMatch = passwordEncoder.matches(password, storedPassword);
        } else {
            passwordMatch = storedPassword.equals(password);
        }
        
        if (!passwordMatch) {
            logger.warn("Password mismatch for user: {}", username);
            throw new BusinessException(ResultCode.USER_PASSWORD_ERROR.getCode(), ResultCode.USER_PASSWORD_ERROR.getMessage());
        }
        
        logger.info("Login successful for user: {}", username);
        return user;
    }

    @Override
    public SysUser register(SysUser user) {
        logger.info("Register attempt for username: {}", user.getUsername());

        // 参数校验
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            throw new BusinessException(ResultCode.FAIL.getCode(), "用户名不能为空");
        }
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            throw new BusinessException(ResultCode.USER_PASSWORD_ERROR.getCode(), "密码不能为空");
        }
        if (user.getRealName() == null || user.getRealName().trim().isEmpty()) {
            throw new BusinessException(ResultCode.FAIL.getCode(), "真实姓名不能为空");
        }

        // 去除用户名前后空格
        user.setUsername(user.getUsername().trim());

        SysUser existing = userMapper.findByUsername(user.getUsername());
        if (existing != null) {
            logger.warn("Username already exists: {}", user.getUsername());
            throw new BusinessException(ResultCode.USER_ALREADY_EXIST.getCode(), ResultCode.USER_ALREADY_EXIST.getMessage());
        }

        // 检查手机号唯一性（支持包含已删除记录的去重检查）
        if (user.getPhone() != null && !user.getPhone().trim().isEmpty()) {
            user.setPhone(user.getPhone().trim());
            QueryWrapper<SysUser> phoneWrapper = new QueryWrapper<>();
            phoneWrapper.eq("phone", user.getPhone());
            phoneWrapper.eq("deleted", 0);
            SysUser phoneUser = userMapper.selectOne(phoneWrapper);
            if (phoneUser != null) {
                logger.warn("Phone already exists: {}", user.getPhone());
                throw new BusinessException(ResultCode.USER_ALREADY_EXIST.getCode(), "手机号已被注册");
            }
        }

        // 检查邮箱唯一性
        if (user.getEmail() != null && !user.getEmail().trim().isEmpty()) {
            user.setEmail(user.getEmail().trim());
            QueryWrapper<SysUser> emailWrapper = new QueryWrapper<>();
            emailWrapper.eq("email", user.getEmail());
            emailWrapper.eq("deleted", 0);
            SysUser emailUser = userMapper.selectOne(emailWrapper);
            if (emailUser != null) {
                logger.warn("Email already exists: {}", user.getEmail());
                throw new BusinessException(ResultCode.USER_ALREADY_EXIST.getCode(), "邮箱已被注册");
            }
        }

        // 检查身份证号唯一性
        if (user.getIdCard() != null && !user.getIdCard().trim().isEmpty()) {
            user.setIdCard(user.getIdCard().trim());
            QueryWrapper<SysUser> idCardWrapper = new QueryWrapper<>();
            idCardWrapper.eq("id_card", user.getIdCard());
            idCardWrapper.eq("deleted", 0);
            SysUser idCardUser = userMapper.selectOne(idCardWrapper);
            if (idCardUser != null) {
                logger.warn("ID card already exists: {}", user.getIdCard());
                throw new BusinessException(ResultCode.USER_ALREADY_EXIST.getCode(), "身份证号已被注册");
            }
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(1);

        // 空字符串转为 null，避免 UNIQUE 约束冲突
        if (user.getEmail() != null && user.getEmail().isEmpty()) user.setEmail(null);
        if (user.getPhone() != null && user.getPhone().isEmpty()) user.setPhone(null);
        if (user.getIdCard() != null && user.getIdCard().isEmpty()) user.setIdCard(null);

        try {
            userMapper.insert(user);
            logger.info("Registration successful for username: {}, id: {}", user.getUsername(), user.getId());
        } catch (Exception e) {
            logger.error("Failed to insert user: {}", user.getUsername(), e);
            String msg = e.getMessage();
            if (msg != null && msg.contains("Duplicate entry")) {
                if (msg.contains("username")) {
                    throw new BusinessException(ResultCode.USER_ALREADY_EXIST.getCode(), "用户名已存在");
                } else if (msg.contains("phone")) {
                    throw new BusinessException(ResultCode.USER_ALREADY_EXIST.getCode(), "手机号已被注册");
                } else if (msg.contains("email")) {
                    throw new BusinessException(ResultCode.USER_ALREADY_EXIST.getCode(), "邮箱已被注册");
                } else if (msg.contains("id_card")) {
                    throw new BusinessException(ResultCode.USER_ALREADY_EXIST.getCode(), "身份证号已被注册");
                }
            }
            throw new BusinessException(ResultCode.INTERNAL_ERROR.getCode(), "注册失败，请稍后重试");
        }

        return user;
    }

    @Override
    public SysUser getById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public List<SysUser> getAll() {
        return userMapper.findAllOrderByCreatedTime();
    }

    @Override
    public void update(SysUser user) {
        userMapper.updateById(user);
    }

    @Override
    public void delete(Long id) {
        userMapper.deleteById(id);
    }
}