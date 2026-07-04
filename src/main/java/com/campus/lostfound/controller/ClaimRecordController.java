package com.campus.lostfound.controller;

import com.campus.lostfound.entity.ClaimRecord;
import com.campus.lostfound.entity.LostItem;
import com.campus.lostfound.entity.FoundItem;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.service.ClaimRecordService;
import com.campus.lostfound.service.LostItemService;
import com.campus.lostfound.service.FoundItemService;
import com.campus.lostfound.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/claim")
public class ClaimRecordController {

    @Resource
    private ClaimRecordService claimRecordService;
    @Resource
    private LostItemService lostItemService;
    @Resource
    private FoundItemService foundItemService;
    @Resource
    private UserService userService;

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody ClaimRecord claimRecord, Authentication auth) {
        Map<String, Object> result = new HashMap<>();
        String username = auth.getName();
        User user = userService.getByUsername(username);
        claimRecord.setClaimUserId(user.getId());
        claimRecord.setStatus("pending");
        claimRecordService.save(claimRecord);
        result.put("code", 200);
        result.put("msg", "申请提交成功");
        return result;
    }

    @GetMapping("/list")
    public List<ClaimRecord> list(@RequestParam Long itemId, @RequestParam String itemType) {
        return claimRecordService.lambdaQuery()
                .eq(ClaimRecord::getItemId, itemId)
                .eq(ClaimRecord::getItemType, itemType)
                .list();
    }

    // 管理员获取所有认领申请
    @GetMapping("/admin/list")
    public List<ClaimRecord> adminList() {
        return claimRecordService.lambdaQuery()
                .orderByDesc(ClaimRecord::getCreateTime)
                .list();
    }

    // 管理员审核认领申请
    @PostMapping("/audit/{id}")
    public Map<String, Object> audit(@PathVariable Long id, @RequestParam String status, Authentication auth) {
        Map<String, Object> result = new HashMap<>();
        String username = auth.getName();
        User currentUser = userService.getByUsername(username);

        if (!"admin".equals(currentUser.getRole())) {
            result.put("code", 403);
            result.put("msg", "无权操作");
            return result;
        }

        ClaimRecord record = claimRecordService.getById(id);
        if (record == null) {
            result.put("code", 404);
            result.put("msg", "申请不存在");
            return result;
        }

        if (!"approved".equals(status) && !"rejected".equals(status)) {
            result.put("code", 400);
            result.put("msg", "状态参数错误");
            return result;
        }

        record.setStatus(status);
        claimRecordService.updateById(record);

        // 如果审核通过，更新对应物品状态为已完成
        if ("approved".equals(status)) {
            if ("lost".equals(record.getItemType())) {
                LostItem item = lostItemService.getById(record.getItemId());
                if (item != null) {
                    item.setStatus("finish");
                    lostItemService.updateById(item);
                }
            } else if ("found".equals(record.getItemType())) {
                FoundItem item = foundItemService.getById(record.getItemId());
                if (item != null) {
                    item.setStatus("finish");
                    foundItemService.updateById(item);
                }
            }
        }

        result.put("code", 200);
        result.put("msg", "审核成功");
        return result;
    }
}