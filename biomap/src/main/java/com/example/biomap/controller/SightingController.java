package com.example.biomap.controller;

import com.example.biomap.dto.sighting.SightingRequest;
import com.example.biomap.dto.sighting.SightingResponse;
import com.example.biomap.entity.AnimalCategory;
import com.example.biomap.security.CurrentUser;
import com.example.biomap.service.ImageUploadService;
import com.example.biomap.service.SightingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/sightings")
public class SightingController {

    @Autowired private SightingService sightingService;
    @Autowired private ImageUploadService imageUploadService;

    //為指定的目擊紀錄上傳圖片
    @PostMapping("/{id}/image")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<?> uploadSightingImage(@PathVariable Long id,
                                                 @RequestParam("file") MultipartFile file,
                                                 @CurrentUser UserDetails currentUser) {
        imageUploadService.processImageUpload(id, file, currentUser.getUsername());
        return ResponseEntity.accepted().body("圖片上傳請求已收到，正在背景處理中。");
    }

    // 查詢所有
    @GetMapping
    public Page<SightingResponse> getAllSightings(
            Pageable pageable,
            @RequestParam(required = false) String species,
            @RequestParam(required = false) AnimalCategory category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {

        return sightingService.getAllSightings(pageable, species, category, from, to);
    }


    //查詢
    @GetMapping("/{id}")
    public ResponseEntity<SightingResponse> getSightingById(@PathVariable Long id) {
        SightingResponse sightingResponse = sightingService.getSightingById(id);
        return ResponseEntity.ok(sightingResponse);
    }

    //新增
    @PostMapping
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<SightingResponse> createSighting(@Valid @RequestBody SightingRequest sightingRequest,
                                                           @CurrentUser UserDetails currentUser) {
        SightingResponse createdSighting = sightingService.createSighting(sightingRequest, currentUser.getUsername());

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest().path("/{id}")
                .buildAndExpand(createdSighting.getId()).toUri();

        return ResponseEntity.created(location).body(createdSighting);
    }

    //更新
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<SightingResponse> updateSighting(@PathVariable Long id,
                                                           @Valid @RequestBody SightingRequest sightingRequest,
                                                           @CurrentUser UserDetails currentUser) {
        SightingResponse updatedSighting = sightingService.updateSighting(id, sightingRequest, currentUser.getUsername());
        return ResponseEntity.ok(updatedSighting);
    }

    //刪除
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER') or @sightingService.getSightingById(#id).user.username == authentication.name")
    public ResponseEntity<?> deleteSighting(@PathVariable Long id, @CurrentUser UserDetails currentUser) {
        sightingService.deleteSighting(id, currentUser.getUsername());
        return ResponseEntity.noContent().build();
    }
}
