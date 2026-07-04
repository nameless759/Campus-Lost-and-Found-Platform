package com.campus.lostfound.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.lostfound.entity.ClaimRecord;

public interface ClaimRecordService extends IService<ClaimRecord> {
    // 统计成功认领数量
    long countSuccess();
}