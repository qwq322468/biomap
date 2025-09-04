package com.example.biomap.controller;

import com.example.biomap.security.CurrentUser;
import com.example.biomap.service.LikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sightings/{sightingId}/like")
public class LikeController {

    @Autowired
    private LikeService likeService;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> toggleLike(@PathVariable Long sightingId, @CurrentUser UserDetails currentUser) {
        likeService.toggleLike(sightingId, currentUser.getUsername());
        return ResponseEntity.ok().build();
    }
}