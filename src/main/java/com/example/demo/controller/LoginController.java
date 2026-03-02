package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin // !!! 重要：允许跨域，让 Vue (8080) 能访问这个接口 (8081)
public class LoginController {

    @Autowired
    private UserMapper userMapper;

    // 前端发送 POST 请求，数据在 RequestBody 里
    @PostMapping("/api/login")
    public Map<String, Object> login(@RequestBody User loginUser) {
        Map<String, Object> result = new HashMap<>();

        // 1. 去数据库查这个用户名
        User dbUser = userMapper.findByUsername(loginUser.getUsername());

        // 2. 判断逻辑
        if (dbUser == null) {
            // 用户不存在
            result.put("code", 400);
            result.put("msg", "用户不存在");
        } else if (!dbUser.getPassword().equals(loginUser.getPassword())) {
            // 密码错误 (注意：实际开发中密码是加密的，这里做演示用明文)
            result.put("code", 400);
            result.put("msg", "密码错误");
        } else {
            // 登录成功
            result.put("code", 200);
            result.put("msg", "登录成功");
            result.put("data", dbUser); // 可以把用户信息返回给前端
        }

        return result;
    }
    @PostMapping("/api/register")
    public Map<String, Object> register(@RequestBody User user) {
        Map<String, Object> result = new HashMap<>();

        // 1. 简单的后端校验（防止空值）
        if (user.getUsername() == null || user.getPassword() == null) {
            result.put("code", 400);
            result.put("msg", "用户名或密码不能为空");
            return result;
        }

        // 2. 查重：判断用户名是否已存在
        User existingUser = userMapper.findByUsername(user.getUsername());
        if (existingUser != null) {
            result.put("code", 400);
            result.put("msg", "该用户名已被注册");
            return result;
        }

        // 3. 插入数据库
        userMapper.insert(user);
        result.put("code", 200);
        result.put("msg", "注册成功");
        return result;
    }
}