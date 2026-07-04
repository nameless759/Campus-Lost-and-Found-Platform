package com.campus.lostfound.controller;

import com.campus.lostfound.entity.Message;
import com.campus.lostfound.service.MessageService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/message")
public class MessageController {

    @Resource
    private MessageService messageService;

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Message message) {
        Map<String, Object> result = new HashMap<>();
        message.setUserId(1L); // 临时处理
        messageService.save(message);
        result.put("code", 200);
        result.put("msg", "留言成功");
        return result;
    }

    @GetMapping("/list")
    public List<Message> list(@RequestParam Long itemId, @RequestParam String itemType) {
        return messageService.lambdaQuery()
                .eq(Message::getItemId, itemId)
                .eq(Message::getItemType, itemType)
                .orderByDesc(Message::getCreateTime)
                .list();
    }
}