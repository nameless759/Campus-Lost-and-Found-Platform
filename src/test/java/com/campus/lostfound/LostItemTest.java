package com.campus.lostfound;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.campus.lostfound.entity.LostItem;
import com.campus.lostfound.entity.User;
import com.campus.lostfound.service.LostItemService;
import com.campus.lostfound.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 失物信息功能测试
 * 对应测试用例 TC006-TC010
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Rollback
public class LostItemTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private LostItemService lostItemService;

    private User publisher;
    private LostItem testLostItem;

    @BeforeEach
    public void initData() {
        // 初始化发布者用户
        publisher = new User();
        publisher.setUsername("publisher");
        publisher.setPassword("123456");
        publisher.setRole("user");
        userService.save(publisher);

        // 初始化测试失物数据
        testLostItem = new LostItem();
        testLostItem.setUserId(publisher.getId());
        testLostItem.setName("黑色钱包");
        testLostItem.setCategoryId(1);
        testLostItem.setDescription("内有身份证、校园卡");
        testLostItem.setStatus("wait");
        testLostItem.setIsDown(0);
        lostItemService.save(testLostItem);
    }

    /**
     * TC006 发布失物
     * 登录后填写失物信息提交发布
     * 预期：发布成功，返回code=200
     */
    @Test
    @WithMockUser(username = "publisher", roles = "user")
    public void testPublishLostItem() throws Exception {
        LostItem newLost = new LostItem();
        newLost.setName("白色无线耳机");
        newLost.setCategoryId(2);
        newLost.setDescription("AirPods Pro，外壳有划痕");

        mockMvc.perform(post("/lost/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newLost)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.msg").value("发布成功"));
    }

    /**
     * TC007 关键词检索
     * 列表页输入物品名称关键词搜索
     * 预期：列表筛选出名称匹配的记录
     */
    @Test
    public void testSearchByName() throws Exception {
        mockMvc.perform(get("/lost/list")
                        .param("name", "钱包"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.records[0].name").value("黑色钱包"));
    }

    /**
     * TC008 分类筛选
     * 选择指定分类查询
     * 预期：列表仅展示该分类下的物品
     */
    @Test
    public void testFilterByCategory() throws Exception {
        mockMvc.perform(get("/lost/list")
                        .param("categoryId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.records[0].categoryId").value(1));
    }

    /**
     * TC009 删除本人信息
     * 用户删除自己发布的失物
     * 预期：删除成功，物品从公开列表消失
     */
    @Test
    @WithMockUser(username = "publisher", roles = "user")
    public void testDeleteOwnLostItem() throws Exception {
        mockMvc.perform(post("/lost/delete/" + testLostItem.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.msg").value("删除成功"));

        // 验证公开列表已查询不到该记录
        mockMvc.perform(get("/lost/list"))
                .andExpect(jsonPath("$.total").value(0));
    }

    /**
     * TC010 越权删除他人信息
     * 普通用户删除他人发布的失物
     * 预期：返回403无权限，删除失败
     */
    @Test
    @WithMockUser(username = "otherUser", roles = "user")
    public void testDeleteOtherLostItemForbidden() throws Exception {
        // 创建越权测试用户
        User otherUser = new User();
        otherUser.setUsername("otherUser");
        otherUser.setPassword("123456");
        otherUser.setRole("user");
        userService.save(otherUser);

        mockMvc.perform(post("/lost/delete/" + testLostItem.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(403))
                .andExpect(jsonPath("$.msg").value("无权删除"));
    }
}