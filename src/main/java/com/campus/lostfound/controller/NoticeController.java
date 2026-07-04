package com.campus.lostfound.controller;

import com.campus.lostfound.entity.Notice;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.service.NoticeService;
import com.campus.lostfound.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Resource
    private NoticeService noticeService;
    @Resource
    private UserService userService;

    @GetMapping("/list")
    public List<Notice> list() {
        return noticeService.lambdaQuery().orderByDesc(Notice::getCreateTime).list();
    }

    // 管理员发布公告
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Notice notice, Authentication auth) {
        Map<String, Object> result = new HashMap<>();
        String username = auth.getName();
        User currentUser = userService.getByUsername(username);

        if (!"admin".equals(currentUser.getRole())) {
            result.put("code", 403);
            result.put("msg", "无权操作");
            return result;
        }

        noticeService.save(notice);
        result.put("code", 200);
        result.put("msg", "发布成功");
        return result;
    }
}