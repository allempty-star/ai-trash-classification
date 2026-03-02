package com.example.demo.controller;

import com.example.demo.mapper.InventoryMapper;
import com.example.demo.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mall")
@CrossOrigin(origins = "*")
public class MallController {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private InventoryMapper inventoryMapper;

    // 1. 购买物品接口
    @PostMapping("/buy")
    @Transactional // 开启事务，保证扣钱和发货同时成功或失败
    public Map<String, Object> buyItem(@RequestBody Map<String, Object> params) {
        String username = (String) params.get("username");
        String itemCode = (String) params.get("itemCode");
        String itemName = (String) params.get("itemName");
        String itemType = (String) params.get("itemType"); // title 或 skin
        Integer price = (Integer) params.get("price");

        // a. 检查是否已经拥有
        if (inventoryMapper.checkOwned(username, itemCode) > 0) {
            return Map.of("code", 400, "msg", "您已经拥有该物品，无需重复购买！");
        }

        // b. 扣除积分 (调用你之前写的 deductPoints，注意里面要判断积分够不够)
        int rows = userMapper.deductPoints(username, price);
        if (rows == 0) {
            return Map.of("code", 400, "msg", "积分不足！");
        }

        // c. 发货 (写入背包表)
        inventoryMapper.addItem(username, itemType, itemCode, itemName);

        return Map.of("code", 200, "msg", "购买成功！");
    }

    // 2. 获取背包列表接口
    @GetMapping("/inventory")
    public Map<String, Object> getInventory(@RequestParam String username) {
        System.out.println(">>> 正在查询背包，前端传来的用户名是：[" + username + "]");
        List<Map<String, Object>> list = inventoryMapper.getInventoryByUsername(username);
        System.out.println(">>> 数据库查到的结果数量：" + list.size());
        return Map.of("code", 200, "data", inventoryMapper.getInventoryByUsername(username));
    }

    // 3. 装备物品接口
    @PostMapping("/equip")
    public Map<String, Object> equipItem(@RequestBody Map<String, Object> params) {
        String username = (String) params.get("username");
        String itemType = (String) params.get("itemType");
        String itemCode = (String) params.get("itemCode");

        // 先把同类的全部卸下，再穿上新的
        inventoryMapper.unequipAllByType(username, itemType);
        inventoryMapper.equipItem(username, itemCode);

        return Map.of("code", 200, "msg", "装备成功！");
    }

    // 4. 卸下物品接口
    @PostMapping("/unequip")
    public Map<String, Object> unequipItem(@RequestBody Map<String, Object> params) {
        String username = (String) params.get("username");
        String itemType = (String) params.get("itemType"); // skin 或 title

        // 直接调用之前写好的方法，把该类型的所有物品状态设为 0
        inventoryMapper.unequipAllByType(username, itemType);

        return Map.of("code", 200, "msg", "已恢复默认装扮！");
    }
}