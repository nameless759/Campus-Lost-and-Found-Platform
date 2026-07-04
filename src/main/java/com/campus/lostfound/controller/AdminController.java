package com.campus.lostfound.controller;

import com.campus.lostfound.entity.Category;
import com.campus.lostfound.entity.FoundItem;
import com.campus.lostfound.entity.LostItem;
import com.campus.lostfound.entity.Notice;
import com.campus.lostfound.service.CategoryService;
import com.campus.lostfound.service.ClaimRecordService;
import com.campus.lostfound.service.FoundItemService;
import com.campus.lostfound.service.LostItemService;
import com.campus.lostfound.service.NoticeService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * @author 实训学生
 * 管理员后台接口
 */
@RestController
@RequestMapping("/admin")
public class AdminController {
    @Resource
    private CategoryService categoryService;
    @Resource
    private NoticeService noticeService;
    @Resource
    private LostItemService lostItemService;
    @Resource
    private FoundItemService foundItemService;
    @Resource
    private ClaimRecordService claimRecordService;

    // 统计数据
    @GetMapping("/stat")
    public Map<String,Object> stat(){
        Map<String,Object> map = new HashMap<>();
        map.put("lostTotal", lostItemService.count());
        map.put("foundTotal", foundItemService.count());
        map.put("claimSuccess", claimRecordService.countSuccess());
        return map;
    }

    // 分类新增/编辑
    @PostMapping("/category/save")
    public Map<String,Object> saveCategory(@RequestBody Category category){
        boolean flag = categoryService.saveOrUpdate(category);
        Map<String,Object> res = new HashMap<>();
        if(flag){
            res.put("code",200);
            res.put("msg","操作成功");
        }else{
            res.put("code",500);
            res.put("msg","操作失败");
        }
        return res;
    }

    // 删除分类
    @DeleteMapping("/category/{id}")
    public Map<String,Object> delCategory(@PathVariable Long id){
        categoryService.removeById(id);
        Map<String,Object> res = new HashMap<>();
        res.put("code",200);
        res.put("msg","删除成功");
        return res;
    }

    // 公告保存
    @PostMapping("/notice/save")
    public Map<String,Object> saveNotice(@RequestBody Notice notice, Authentication auth){
        String username = auth.getName();
        // 可根据用户名查询管理员ID赋值notice.setAdminId();
        boolean flag = noticeService.saveOrUpdate(notice);
        Map<String,Object> res = new HashMap<>();
        if(flag){
            res.put("code",200);
            res.put("msg","公告发布成功");
        }else{
            res.put("code",500);
            res.put("msg","发布失败");
        }
        return res;
    }

    // 管理员下架失物
    @PostMapping("/lost/down/{id}")
    public Map<String,Object> downLost(@PathVariable Long id){
        LostItem item = lostItemService.getById(id);
        item.setIsDown(1);
        lostItemService.updateById(item);
        Map<String,Object> res = new HashMap<>();
        res.put("code",200);
        res.put("msg","已下架违规失物");
        return res;
    }

    // 管理员下架招领
    @PostMapping("/found/down/{id}")
    public Map<String,Object> downFound(@PathVariable Long id){
        FoundItem item = foundItemService.getById(id);
        item.setIsDown(1);
        foundItemService.updateById(item);
        Map<String,Object> res = new HashMap<>();
        res.put("code",200);
        res.put("msg","已下架违规招领");
        return res;
    }
}