package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserMapper userMapper;

    // 1. 用户信息
    @GetMapping("/info")
    public Map<String, Object> getUserInfo(@RequestParam String username) {
        User user = userMapper.findByUsername(username);
        return Map.of("code", 200, "data", user);
    }

    // 2. 昵称
    @PostMapping("/update")
    public Map<String, Object> updateNickname(@RequestBody User user) {
        // 使用 username 作为查找条件
        userMapper.updateNickname(user.getUsername(), user.getNickname());
        return Map.of("code", 200, "msg", "修改成功");
    }

    // 3. 加积分
    @PostMapping("/addPoints")
    public Map<String, Object> addPoints(@RequestBody Map<String, Object> params) {
        String username = (String) params.get("username"); // 拿 String
        Integer points = (Integer) params.get("points");

        userMapper.addPoints(username, points);
        return Map.of("code", 200, "msg", "积分到账！");
    }
    // 商城jiekou
    @PostMapping("/redeem")
    public Map<String, Object> redeemItem(@RequestBody Map<String, Object> params) {
        String username = (String) params.get("username");
        Integer price = (Integer) params.get("price");

        // 执行扣分
        int result = userMapper.deductPoints(username, price);

        if (result > 0) {
            return Map.of("code", 200, "msg", "兑换成功！");
        } else {
            return Map.of("code", 400, "msg", "积分不足，无法兑换");
        }
    }
}