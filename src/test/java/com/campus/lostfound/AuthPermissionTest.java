package com.campus.lostfound;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 登录认证与权限测试
 * 对应测试用例 TC003、TC004、TC005
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class AuthPermissionTest {

    @Autowired
    private MockMvc mockMvc;

    /**
     * TC003 正确账号登录
     * 输入正确用户名密码提交登录
     * 预期：登录成功，重定向到系统首页
     */
    @Test
    public void testLoginSuccess() throws Exception {
        // 先注册测试账号
        String registerBody = "{\"username\":\"testLogin\",\"password\":\"123456\"}";
        mockMvc.perform(post("/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerBody));

        // 提交表单登录
        mockMvc.perform(post("/login")
                        .param("username", "testLogin")
                        .param("password", "123456"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    /**
     * TC004 错误密码登录
     * 输入正确用户名、错误密码提交
     * 预期：登录失败，重定向回登录错误页
     */
    @Test
    public void testLoginFailWithWrongPassword() throws Exception {
        mockMvc.perform(post("/login")
                        .param("username", "testLogin")
                        .param("password", "wrongPwd"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
    }

    /**
     * TC005 管理员权限校验
     * 普通用户访问 /admin 路径
     * 预期：无权限，返回403状态码
     */
    @Test
    @WithMockUser(username = "normalUser", roles = "user")
    public void testUserAccessAdminForbidden() throws Exception {
        mockMvc.perform(get("/admin/stat"))
                .andExpect(status().isForbidden());
    }
}