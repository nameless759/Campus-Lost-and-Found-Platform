package com.campus.lostfound.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.entity.LostItem;
import com.campus.lostfound.entity.FoundItem;
import com.campus.lostfound.entity.ClaimRecord;
import com.campus.lostfound.mapper.UserMapper;
import com.campus.lostfound.service.UserService;
import com.campus.lostfound.service.LostItemService;
import com.campus.lostfound.service.FoundItemService;
import com.campus.lostfound.service.ClaimRecordService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Resource
    private LostItemService lostItemService;
    @Resource
    private FoundItemService foundItemService;
    @Resource
    private ClaimRecordService claimRecordService;

    @Override
    public User getByUsername(String username) {
        return lambdaQuery().eq(User::getUsername, username).one();
    }

    @Override
    public List<LostItem> getMyLost(Long userId) {
        return lostItemService.lambdaQuery().eq(LostItem::getUserId, userId).list();
    }

    @Override
    public List<FoundItem> getMyFound(Long userId) {
        return foundItemService.lambdaQuery().eq(FoundItem::getUserId, userId).list();
    }

    @Override
    public List<ClaimRecord> getMyClaim(Long userId) {
        return claimRecordService.lambdaQuery().eq(ClaimRecord::getClaimUserId, userId).list();
    }
}