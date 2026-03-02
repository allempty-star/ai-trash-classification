package com.example.demo.entity;

public class User {
    private String username;
    private String password;
    private String nickname;
    private Integer points;
    private String role;
    // 省略 Getter 和 Setter 方法 (在 IDEA 里按 Alt+Insert 可以自动生成)
    // 必须生成 Getter/Setter，否则后面拿不到数据！

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public Integer getPoints() { return points; }

    public void setPoints(Integer points) { this.points = points; }

    public String getRole() { return role; }

    public void setRole(String role) { this.role = role; }
}