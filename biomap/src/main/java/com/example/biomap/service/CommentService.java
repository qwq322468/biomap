package com.example.biomap.service;

import com.example.biomap.dto.comment.CommentRequest;
import com.example.biomap.dto.comment.CommentResponse;
import com.example.biomap.dto.user.UserSummary;
import com.example.biomap.entity.Comment;
import com.example.biomap.entity.Sighting;
import com.example.biomap.entity.User;
import com.example.biomap.exception.ResourceNotFoundException;
import com.example.biomap.repository.CommentRepository;
import com.example.biomap.repository.SightingRepository;
import com.example.biomap.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CommentService {

    @Autowired private CommentRepository commentRepository;
    @Autowired private SightingRepository sightingRepository;
    @Autowired private UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<CommentResponse> getCommentsBySightingId(Long sightingId, Pageable pageable) {
        return commentRepository.findBySightingId(sightingId, pageable).map(this::mapToCommentResponse);
    }

    @Transactional
    public CommentResponse createComment(Long sightingId, CommentRequest request, String username) {
        Sighting sighting = sightingRepository.findById(sightingId)
                .orElseThrow(() -> new ResourceNotFoundException("Sighting", "id", sightingId));
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        Comment comment = Comment.builder()
                .content(request.getContent())
                .sighting(sighting)
                .user(user)
                .build();

        return mapToCommentResponse(commentRepository.save(comment));
    }

    @Transactional
    public void deleteComment(Long commentId, String username) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", "id", commentId));

        // 獲取當前使用者的認證資訊
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // 檢查使用者是否為 ADMIN 或 MANAGER
        boolean isAdminOrManager = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_ADMIN") || role.equals("ROLE_MANAGER"));

        // 檢查使用者是否為留言的擁有者
        boolean isOwner = comment.getUser().getUsername().equals(username);

        // 只有 ADMIN / MANAGER 或留言的擁有者可以刪除
        if (!isAdminOrManager && !isOwner) {
            throw new AccessDeniedException("你沒有權限刪除此留言");
        }

        commentRepository.delete(comment);
    }

    private CommentResponse mapToCommentResponse(Comment comment) {
        CommentResponse response = new CommentResponse();
        response.setId(comment.getId());
        response.setContent(comment.getContent());
        response.setCreatedAt(comment.getCreatedAt());
        response.setUser(new UserSummary(comment.getUser().getId(), comment.getUser().getUsername()));
        return response;
    }
}