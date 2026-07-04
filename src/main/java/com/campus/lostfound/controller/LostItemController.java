package com.campus.lostfound.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostfound.entity.LostItem;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.service.LostItemService;
import com.campus.lostfound.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/lost")
public class LostItemController {

    @Resource
    private LostItemService lostItemService;
    @Resource
    private UserService userService;

    @GetMapping("/list")
    public Map<String, Object> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String status) {

        LambdaQueryWrapper<LostItem> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like(LostItem::getName, name);
        }
        if (categoryId != null) {
            wrapper.eq(LostItem::getCategoryId, categoryId);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(LostItem::getStatus, status);
        }
        wrapper.eq(LostItem::getIsDown, 0); // 只显示未下架的
        wrapper.orderByDesc(LostItem::getCreateTime);

        Page<LostItem> page = lostItemService.page(new Page<>(pageNum, pageSize), wrapper);
        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        return result;
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody LostItem lostItem, Authentication auth) {
        Map<String, Object> result = new HashMap<>();
        String username = auth.getName();
        User user = userService.getByUsername(username);
        lostItem.setUserId(user.getId());
        lostItem.setStatus("wait");
        lostItem.setIsDown(0);
        lostItemService.save(lostItem);
        result.put("code", 200);
        result.put("msg", "发布成功");
        return result;
    }

    @GetMapping("/detail/{id}")
    public LostItem detail(@PathVariable Long id) {
        return lostItemService.getById(id);
    }

    // 管理员删除失物信息（逻辑删除，设置 isDown=1）
    @PostMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id, Authentication auth) {
        Map<String, Object> result = new HashMap<>();
        String username = auth.getName();
        User currentUser = userService.getByUsername(username);

        LostItem item = lostItemService.getById(id);
        if (item == null) {
            result.put("code", 404);
            result.put("msg", "信息不存在");
            return result;
        }

        // 管理员可以删除任何人的，普通用户只能删除自己的
        if (!"admin".equals(currentUser.getRole()) && !item.getUserId().equals(currentUser.getId())) {
            result.put("code", 403);
            result.put("msg", "无权删除");
            return result;
        }

        item.setIsDown(1);
        lostItemService.updateById(item);
        result.put("code", 200);
        result.put("msg", "删除成功");
        return result;
    }

    // 管理员获取所有失物（包括已下架）
    @GetMapping("/admin/list")
    public Map<String, Object> adminList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        Page<LostItem> page = lostItemService.page(
                new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<LostItem>().orderByDesc(LostItem::getCreateTime)
        );
        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        return result;
    }
}