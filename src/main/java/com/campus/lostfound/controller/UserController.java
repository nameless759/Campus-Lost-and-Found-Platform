package com.campus.lostfound.controller;

import com.campus.lostfound.entity.User;
import com.campus.lostfound.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody User user) {
        Map<String, Object> result = new HashMap<>();
        User exist = userService.lambdaQuery().eq(User::getUsername, user.getUsername()).one();
        if (exist != null) {
            result.put("code", 400);
            result.put("msg", "用户名已存在");
            return result;
        }
        user.setRole("user");
        userService.save(user);
        result.put("code", 200);
        result.put("msg", "注册成功");
        return result;
    }

    @GetMapping("/info")
    public User info(Authentication auth) {
        String username = auth.getName();
        return userService.getByUsername(username);
    }

    // 管理员获取用户列表
    @GetMapping("/list")
    public Map<String, Object> list(Authentication auth) {
        Map<String, Object> result = new HashMap<>();
        String username = auth.getName();
        User currentUser = userService.getByUsername(username);

        if (!"admin".equals(currentUser.getRole())) {
            result.put("code", 403);
            result.put("msg", "无权操作");
            return result;
        }

        List<User> list = userService.list();
        result.put("code", 200);
        result.put("data", list);
        return result;
    }
}