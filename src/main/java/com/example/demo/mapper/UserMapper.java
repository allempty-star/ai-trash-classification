package com.example.demo.mapper;

import com.example.demo.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

@Mapper //一个操作数据库的接口
public interface UserMapper {

    // 查找用户
    @Select("SELECT * FROM user WHERE username = #{username}")
    User findByUsername(String username);

    @Insert("INSERT INTO user(username, password, nickname) VALUES(#{username}, #{password}, #{nickname})")//插入新的用户
    int insert(User user);

    // 3. 【修改】根据用户名修改昵称
    @Update("UPDATE user SET nickname = #{nickname} WHERE username = #{username}")
    void updateNickname(String username, String nickname);

    // 4. 【修改】根据用户名加积分
    @Update("UPDATE user SET points = points + #{points} WHERE username = #{username}")
    void addPoints(String username, Integer points);

    @Update("UPDATE user SET points = points - #{price} WHERE username = #{username} AND points >= #{price}")
    int deductPoints(String username, Integer price);

    // 在 UserMapper 接口里添加：

    @Select("SELECT count(*) FROM user")
    int countUsers();

    @Select("SELECT  username, nickname, `role`, points FROM user")
    List<Map<String, Object>> findAllUsers();
}