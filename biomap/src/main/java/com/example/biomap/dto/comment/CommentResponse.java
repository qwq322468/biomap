package com.example.biomap.dto.comment;

import com.example.biomap.dto.user.UserSummary;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CommentResponse {
    private Long id;
    private String content;
    private LocalDateTime createdAt;
    private UserSummary user;
}