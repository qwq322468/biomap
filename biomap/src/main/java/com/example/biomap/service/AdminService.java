package com.example.biomap.service;

import com.example.biomap.dto.user.UserDetailResponse;
import com.example.biomap.dto.user.UserUpdateRequest;
import com.example.biomap.entity.Role;
import com.example.biomap.entity.User;
import com.example.biomap.exception.AppException;
import com.example.biomap.exception.ResourceNotFoundException;
import com.example.biomap.repository.RoleRepository;
import com.example.biomap.repository.SightingRepository;
import com.example.biomap.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private SightingRepository sightingRepository;

    // 獲取所有使用者列表
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public Page<UserDetailResponse> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable).map(this::mapToUserDetailResponse);
    }

    // 更新使用者角色或狀態
    @Transactional
    @PreAuthorize("hasRole('ADMIN')") // 只有 ADMIN 能改
    public UserDetailResponse updateUser(Long userId, UserUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Role newRole = roleRepository.findByName(request.getRoleName())
                .orElseThrow(() -> new AppException("找不到角色: " + request.getRoleName()));

        user.setRole(newRole);
        user.setEnabled(request.getEnabled());

        User updatedUser = userRepository.save(user);
        return mapToUserDetailResponse(updatedUser);
    }

    // 管理員刪除任一筆紀錄
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public void deleteSighting(Long sightingId) {
        if (!sightingRepository.existsById(sightingId)) {
            throw new ResourceNotFoundException("Sighting", "id", sightingId);
        }
        sightingRepository.deleteById(sightingId);
    }

    private UserDetailResponse mapToUserDetailResponse(User user) {
        UserDetailResponse response = new UserDetailResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole().getName());
        response.setEnabled(user.isEnabled());
        response.setCreatedAt(user.getCreatedAt());
        return response;
    }
}
