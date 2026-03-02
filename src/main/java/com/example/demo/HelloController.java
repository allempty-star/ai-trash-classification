package com.example.demo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    // 当用户访问 http://ip:端口/hello 时，执行这个方法
    @GetMapping("/hello")
    public String sayHello() {
        return "Hello Spring Boot! 部署成功啦！";
    }
}