package com.example.biomap.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

//本地註冊請求
@Data
public class SignUpRequest {
    @NotBlank
    @Size(min = 3, max = 20, message = "使用者名稱長度必須在 3 到 20 之間")
    private String username;

    @NotBlank
    @Email(message = "請輸入有效的電子郵件地址")
    private String email;

    @NotBlank
    @Size(min = 6, max = 40, message = "密碼長度必須在 6 到 40 之間")
    private String password;
}