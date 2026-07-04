package com.campus.lostfound.controller;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {
    @GetMapping("/testPwd")
    public String test() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String dbPwd = "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";
        boolean match = encoder.matches("123", dbPwd);
        return "密码匹配结果：" + match;
    }
}