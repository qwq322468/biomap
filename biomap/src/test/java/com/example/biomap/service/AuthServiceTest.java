package com.example.biomap.service;

import com.example.biomap.dto.auth.SignUpRequest;
import com.example.biomap.entity.Role;
import com.example.biomap.entity.User;
import com.example.biomap.exception.AppException;
import com.example.biomap.repository.RoleRepository;
import com.example.biomap.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

// AuthService 的單元測試
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock // 建立一個 UserRepository 的模擬物件
    private UserRepository userRepository;

    @Mock // 建立一個 RoleRepository 的模擬物件
    private RoleRepository roleRepository;

    @Mock // 建立一個 PasswordEncoder 的模擬物件
    private PasswordEncoder passwordEncoder;

    @InjectMocks // 建立一個 AuthService 的實例，並將上述的 Mock 物件注入進去
    private AuthService authService;

    private SignUpRequest signUpRequest;
    private Role userRole;

    @BeforeEach
    void setUp() {
        // 在每個測試方法執行前，準備好測試資料
        signUpRequest = new SignUpRequest();
        signUpRequest.setUsername("testuser");
        signUpRequest.setEmail("test@example.com");
        signUpRequest.setPassword("password123");

        userRole = new Role(1, "ROLE_USER");
    }

    @Test
    void registerUser_Success() {
        // 安排 (Arrange)
        // 當 userRepository.existsByUsername 被呼叫時，回傳 false
        when(userRepository.existsByUsername("testuser")).thenReturn(false);
        // 當 userRepository.existsByEmail 被呼叫時，回傳 false
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        // 當 roleRepository.findByName 被呼叫時，回傳我們準備好的 Role
        when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.of(userRole));
        // 當 passwordEncoder.encode 被呼叫時，回傳一個 "加密後" 的密碼
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        // 當 userRepository.save 被呼叫時，回傳一個 User 物件
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // 行動 (Act)
        User result = authService.registerUser(signUpRequest);

        // 斷言 (Assert)
        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        assertEquals("test@example.com", result.getEmail());
        assertEquals("encodedPassword", result.getPassword());
        assertEquals("ROLE_USER", result.getRole().getName());
    }

    @Test
    void registerUser_UsernameAlreadyExists_ThrowsAppException() {
        // 安排 (Arrange)
        when(userRepository.existsByUsername("testuser")).thenReturn(true);

        // 行動 & 斷言 (Act & Assert)
        AppException exception = assertThrows(AppException.class, () -> {
            authService.registerUser(signUpRequest);
        });

        assertEquals("錯誤：該使用者名稱已被註冊！", exception.getMessage());
    }
}