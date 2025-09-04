package com.example.biomap.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

//使用者登入請求
@Data
public class LoginRequest {
    @NotBlank(message = "使用者名稱不得為空")
    private String username;

    @NotBlank(message = "密碼不得為空")
    private String password;
}
