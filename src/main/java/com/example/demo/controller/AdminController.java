package com.example.demo.controller;

import com.example.demo.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private UserMapper userMapper;

    // 1. 获取仪表盘统计数据 (为了毕设演示，我们部分数据可以模拟，部分查库)
    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        // 统计总用户数
        int userCount = userMapper.countUsers(); // 需在Mapper加这个方法

        // 模拟一些高大上的数据 (实际开发中应从数据库查)
        Map<String, Object> data = new HashMap<>();
        data.put("totalUsers", userCount);
        data.put("totalImages", 1284); // 假装识别了这么多图片
        data.put("totalPoints", 45000); // 假装总积分
        data.put("todayActive", 12);   // 今日活跃

        // 图表数据：近7天垃圾识别量 (模拟数据)
        data.put("chartData", new int[]{120, 132, 101, 134, 90, 230, 210});

        return Map.of("code", 200, "data", data);
    }

    // 2. 获取用户列表
    @GetMapping("/users")
    public Map<String, Object> getUserList() {
        List<Map<String, Object>> users = userMapper.findAllUsers();
        return Map.of("code", 200, "data", users);
    }

}