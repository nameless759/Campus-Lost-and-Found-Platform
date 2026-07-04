package com.campus.lostfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("found_item")
public class FoundItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String name;
    private Integer categoryId;
    private String description;
    private String imgUrl;
    private String foundAddress;
    private String foundTime;
    private String contact;
    private String status;
    private Integer isDown;  // 新增：0未下架 1已下架
    private LocalDateTime createTime;
}