package com.example.biomap.dto.user;

import lombok.Data;
import java.time.LocalDateTime;

//管理員查詢使用者詳細資訊
@Data
public class UserDetailResponse {
    private Long id;
    private String username;
    private String email;
    private String role;
    private boolean enabled;
    private LocalDateTime createdAt;
}

