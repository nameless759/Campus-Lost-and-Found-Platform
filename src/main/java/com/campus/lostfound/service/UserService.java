package com.campus.lostfound.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.entity.LostItem;
import com.campus.lostfound.entity.FoundItem;
import com.campus.lostfound.entity.ClaimRecord;
import java.util.List;

public interface UserService extends IService<User> {
    User getByUsername(String username);
    List<LostItem> getMyLost(Long userId);
    List<FoundItem> getMyFound(Long userId);
    List<ClaimRecord> getMyClaim(Long userId);
}