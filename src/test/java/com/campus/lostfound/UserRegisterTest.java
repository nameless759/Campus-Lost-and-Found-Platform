package com.campus.lostfound;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.campus.lostfound.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 用户注册功能测试
 * 对应测试用例 TC001、TC002
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Rollback
public class UserRegisterTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * TC001 正常注册
     * 输入未占用的用户名与密码，提交注册
     * 预期：返回code=200，注册成功
     */
    @Test
    public void testRegisterSuccess() throws Exception {
        User user = new User();
        user.setUsername("testUser001");
        user.setPassword("123456");
        user.setNickname("测试用户001");

        mockMvc.perform(post("/user/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.msg").value("注册成功"));
    }

    /**
     * TC002 用户名重复注册
     * 输入已存在的用户名提交注册
     * 预期：返回code=400，提示用户名已存在
     */
    @Test
    public void testRegisterDuplicateUsername() throws Exception {
        // 先注册一个用户
        User user = new User();
        user.setUsername("testUser002");
        user.setPassword("123456");
        mockMvc.perform(post("/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(user)));

        // 重复注册同一个用户名
        mockMvc.perform(post("/user/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.msg").value("用户名已存在"));
    }
}