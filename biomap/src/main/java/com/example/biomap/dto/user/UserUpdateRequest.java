package com.example.biomap.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

//管理員更新使用者資訊
@Data
public class UserUpdateRequest {
    @NotBlank(message = "角色名稱不得為空")
    private String roleName;

    @NotNull(message = "啟用狀態不得為空")
    private Boolean enabled;
}