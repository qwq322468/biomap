package com.example.biomap.controller;

import com.example.biomap.dto.comment.CommentRequest;
import com.example.biomap.dto.comment.CommentResponse;
import com.example.biomap.security.CurrentUser;
import com.example.biomap.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sightings/{sightingId}/comments")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @GetMapping
    public Page<CommentResponse> getComments(@PathVariable Long sightingId, Pageable pageable) {
        return commentService.getCommentsBySightingId(sightingId, pageable);
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CommentResponse> createComment(@PathVariable Long sightingId,
                                                         @Valid @RequestBody CommentRequest request,
                                                         @CurrentUser UserDetails currentUser) {
        CommentResponse comment = commentService.createComment(sightingId, request, currentUser.getUsername());
        return ResponseEntity.ok(comment);
    }

    @DeleteMapping("/{commentId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> deleteComment(@PathVariable Long sightingId,
                                           @PathVariable Long commentId,
                                           @CurrentUser UserDetails currentUser) {
        commentService.deleteComment(commentId, currentUser.getUsername());
        return ResponseEntity.noContent().build();
    }
}
