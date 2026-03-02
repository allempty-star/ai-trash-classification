package com.example.demo.mapper;

import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

@Mapper
public interface InventoryMapper {

    // 1. 添加物品到背包
    @Insert("INSERT INTO user_inventory(username, item_type, item_code, item_name) " +
            "VALUES(#{username}, #{itemType}, #{itemCode}, #{itemName})")
    int addItem(String username, String itemType, String itemCode, String itemName);

    // 2. 查询用户是否已经拥有该物品（防止重复购买）
    @Select("SELECT COUNT(*) FROM user_inventory WHERE username = #{username} AND item_code = #{itemCode}")
    int checkOwned(String username, String itemCode);

    // 3. 获取我的背包列表
    @Select("SELECT * FROM user_inventory WHERE username = #{username}")
    List<Map<String, Object>> getInventoryByUsername(@Param("username") String username);

    // 4. 卸下某种类型的所有物品 (比如换皮肤前，先把所有皮肤设为未装备)
    @Update("UPDATE user_inventory SET is_equipped = 0 WHERE username = #{username} AND item_type = #{itemType}")
    void unequipAllByType(String username, String itemType);

    // 5. 装备指定物品
    @Update("UPDATE user_inventory SET is_equipped = 1 WHERE username = #{username} AND item_code = #{itemCode}")
    void equipItem(String username, String itemCode);
}