package com.example.serviceuser.controller;

import com.example.serviceuser.entity.SysUser;
import com.example.serviceuser.service.UserService;
import com.example.common.result.Result;
import com.example.common.result.ResultCode;
import com.example.common.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        SysUser user = userService.login(username, password);
        String token = JwtUtil.generateToken(user.getId());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("realName", user.getRealName());
        result.put("userType", user.getUserType() != null ? user.getUserType() : "patient");
        
        return Result.success(result);
    }

    @PostMapping("/register")
    public Result<SysUser> register(@RequestBody SysUser user) {
        logger.info("Register request for username: {}", user.getUsername());
        SysUser savedUser = userService.register(user);
        logger.info("Register successful for username: {}", savedUser.getUsername());
        return Result.success("注册成功", savedUser);
    }

    @GetMapping("/info")
    public Result<SysUser> getUserInfo(@RequestHeader("X-User-Id") Long userId) {
        SysUser user = userService.getById(userId);
        return Result.success(user);
    }

    @GetMapping("/list")
    public Result<List<SysUser>> getUserList() {
        List<SysUser> users = userService.getAll();
        return Result.success(users);
    }

    @PutMapping("/update")
    public Result<Void> updateUser(@RequestBody SysUser user) {
        userService.update(user);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.delete(id);
        return Result.success();
    }

    @PutMapping("/updateType")
    public Result<Void> updateUserType(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("id").toString());
        String userType = params.get("userType").toString();
        SysUser user = userService.getById(userId);
        if (user != null) {
            user.setUserType(userType);
            userService.update(user);
            return Result.success("更新成功");
        }
        return Result.fail(ResultCode.USER_NOT_EXIST);
    }
}