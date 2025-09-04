package com.example.biomap.dto.auth;

import lombok.Data;

//登入成功後回應給前端的 DTO
@Data
public class JwtAuthenticationResponse {
    private String accessToken;
    private String tokenType = "Bearer";

    public JwtAuthenticationResponse(String accessToken) {
        this.accessToken = accessToken;
    }
}

