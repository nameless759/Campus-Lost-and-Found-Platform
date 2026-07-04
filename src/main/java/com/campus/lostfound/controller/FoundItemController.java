package com.campus.lostfound.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostfound.entity.FoundItem;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.service.FoundItemService;
import com.campus.lostfound.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/found")
public class FoundItemController {

    @Resource
    private FoundItemService foundItemService;
    @Resource
    private UserService userService;

    @GetMapping("/list")
    public Map<String, Object> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String status) {

        LambdaQueryWrapper<FoundItem> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like(FoundItem::getName, name);
        }
        if (categoryId != null) {
            wrapper.eq(FoundItem::getCategoryId, categoryId);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(FoundItem::getStatus, status);
        }
        wrapper.eq(FoundItem::getIsDown, 0);
        wrapper.orderByDesc(FoundItem::getCreateTime);

        Page<FoundItem> page = foundItemService.page(new Page<>(pageNum, pageSize), wrapper);
        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        return result;
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody FoundItem foundItem, Authentication auth) {
        Map<String, Object> result = new HashMap<>();
        String username = auth.getName();
        User user = userService.getByUsername(username);
        foundItem.setUserId(user.getId());
        foundItem.setStatus("wait");
        foundItem.setIsDown(0);
        foundItemService.save(foundItem);
        result.put("code", 200);
        result.put("msg", "发布成功");
        return result;
    }

    @GetMapping("/detail/{id}")
    public FoundItem detail(@PathVariable Long id) {
        return foundItemService.getById(id);
    }

    // 管理员删除招领信息
    @PostMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id, Authentication auth) {
        Map<String, Object> result = new HashMap<>();
        String username = auth.getName();
        User currentUser = userService.getByUsername(username);

        FoundItem item = foundItemService.getById(id);
        if (item == null) {
            result.put("code", 404);
            result.put("msg", "信息不存在");
            return result;
        }

        if (!"admin".equals(currentUser.getRole()) && !item.getUserId().equals(currentUser.getId())) {
            result.put("code", 403);
            result.put("msg", "无权删除");
            return result;
        }

        item.setIsDown(1);
        foundItemService.updateById(item);
        result.put("code", 200);
        result.put("msg", "删除成功");
        return result;
    }

    // 管理员获取所有招领
    @GetMapping("/admin/list")
    public Map<String, Object> adminList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        Page<FoundItem> page = foundItemService.page(
                new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<FoundItem>().orderByDesc(FoundItem::getCreateTime)
        );
        Map<String, Object> result = new HashMap<>();
        result.put("records", page.getRecords());
        result.put("total", page.getTotal());
        return result;
    }
}