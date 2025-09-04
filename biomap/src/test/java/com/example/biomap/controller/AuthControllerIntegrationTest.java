package com.example.biomap.controller;

import com.example.biomap.dto.auth.LoginRequest;
import com.example.biomap.dto.auth.SignUpRequest;
import com.example.biomap.entity.Role;
import com.example.biomap.repository.RoleRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * AuthController 的整合測試。
 */
@SpringBootTest // 載入完整的 Spring Boot 應用程式上下文
@AutoConfigureMockMvc // 自動設定 MockMvc
@Transactional // 確保每個測試方法都在一個交易中執行，並在結束後回滾，避免測試間互相影響
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc; // 用於模擬 HTTP 請求

    @Autowired
    private ObjectMapper objectMapper; // 用於將 Java 物件轉換為 JSON 字串

    @Autowired
    private RoleRepository roleRepository;

    @BeforeEach
    void setUp() {
        // 在測試前，確保 ROLE_USER 存在於 H2 資料庫中
        if (roleRepository.findByName("ROLE_USER").isEmpty()) {
            roleRepository.save(new Role(null, "ROLE_USER"));
        }
    }

    @Test
    void signup_whenValidRequest_shouldReturnCreated() throws Exception {
        SignUpRequest signUpRequest = new SignUpRequest();
        signUpRequest.setUsername("newuser");
        signUpRequest.setEmail("newuser@example.com");
        signUpRequest.setPassword("password123");

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signUpRequest)))
                .andExpect(status().isCreated()) // 期望 HTTP 狀態碼為 201 Created
                .andExpect(content().string("使用者註冊成功！"))
                .andExpect(header().exists("Location")); // 期望回應標頭中包含 Location
    }

    @Test
    void signin_whenValidCredentials_shouldReturnJwt() throws Exception {
        // 1. 先註冊一個使用者
        signup_whenValidRequest_shouldReturnCreated();

        // 2. 使用該使用者的憑證登入
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("newuser");
        loginRequest.setPassword("password123");

        mockMvc.perform(post("/api/auth/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk()) // 期望 HTTP 狀態碼為 200 OK
                .andExpect(jsonPath("$.accessToken").exists()) // 期望回應的 JSON 中包含 accessToken
                .andExpect(jsonPath("$.tokenType").value("Bearer")); // 期望 tokenType 為 Bearer
    }
}
