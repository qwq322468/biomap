package com.example.biomap.controller;

import com.example.biomap.dto.user.UserDetailResponse;
import com.example.biomap.dto.user.UserUpdateRequest;
import com.example.biomap.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class AdminController {

    @Autowired
    private AdminService adminService;

    // 獲取所有使用者列表
    @GetMapping("/users")
    public Page<UserDetailResponse> getAllUsers(Pageable pageable) {
        return adminService.getAllUsers(pageable);
    }

    // 更新指定使用者的角色或狀態
    @PutMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')") // 只有 ADMIN 可以改角色與狀態
    public ResponseEntity<UserDetailResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request) {
        UserDetailResponse updatedUser = adminService.updateUser(id, request);
        return ResponseEntity.ok(updatedUser);
    }

    // 刪除任何一筆目擊紀錄
    @DeleteMapping("/sightings/{id}")
    public ResponseEntity<?> deleteSighting(@PathVariable Long id) {
        adminService.deleteSighting(id);
        return ResponseEntity.noContent().build();
    }
}
