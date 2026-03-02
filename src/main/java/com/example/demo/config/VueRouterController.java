package com.example.demo.config; // 注意改成你的包名

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class VueRouterController implements ErrorController {

    // 拦截所有由 Spring Boot 抛出的错误（比如刷新页面找不到路径产生的 404）
    @RequestMapping("/error")
    public String handleError() {
        // 统统转发给静态目录下的 index.html，让 Vue 自己的路由去接管！
        return "forward:/index.html";
    }
}