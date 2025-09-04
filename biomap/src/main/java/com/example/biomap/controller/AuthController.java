package com.example.biomap.controller;

import com.example.biomap.dto.auth.JwtAuthenticationResponse;
import com.example.biomap.dto.auth.LoginRequest;
import com.example.biomap.dto.auth.SignUpRequest;
import com.example.biomap.entity.User;
import com.example.biomap.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

//處理使用者認證相關的 API 端點，例如註冊和登入
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

   //處理使用者登入請求
    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        String jwt = authService.signIn(loginRequest);
        return ResponseEntity.ok(new JwtAuthenticationResponse(jwt));
    }

    //處理使用者註冊請求
    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignUpRequest signUpRequest) {
        User result = authService.registerUser(signUpRequest);

        // 建立新資源的 URI
        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath().path("/api/users/{username}")
                .buildAndExpand(result.getUsername()).toUri();

        // 回傳 201 Created 狀態碼，並在 Location 標頭中提供新資源的 URI
        return ResponseEntity.created(location).body("使用者註冊成功！");
    }
}
