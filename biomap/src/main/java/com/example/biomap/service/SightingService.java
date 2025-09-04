package com.example.biomap.service;

import com.example.biomap.dto.sighting.SightingRequest;
import com.example.biomap.dto.sighting.SightingResponse;
import com.example.biomap.dto.user.UserSummary;
import com.example.biomap.entity.AnimalCategory;
import com.example.biomap.entity.Sighting;
import com.example.biomap.entity.User;
import com.example.biomap.exception.ResourceNotFoundException;
import com.example.biomap.repository.CommentRepository;
import com.example.biomap.repository.SightingLikeRepository;
import com.example.biomap.repository.SightingRepository;
import com.example.biomap.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SightingService {

    private final SightingRepository sightingRepository;
    private final UserRepository userRepository;
    private final SightingLikeRepository likeRepository;
    private final CommentRepository commentRepository;

    @Transactional(readOnly = true)
    public Page<SightingResponse> getAllSightings(Pageable pageable, String species, AnimalCategory category, LocalDateTime from, LocalDateTime to) {
        Specification<Sighting> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(species)) {
                predicates.add(cb.like(cb.lower(root.get("species")), "%" + species.toLowerCase() + "%"));
            }
            if (category != null) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (from != null && to != null) {
                predicates.add(cb.between(root.get("seenAt"), from, to));
            } else if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("seenAt"), from));
            } else if (to != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("seenAt"), to));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return sightingRepository.findAll(spec, pageable)
                .map(this::mapToSightingResponse);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "sightings", key = "#id")
    public SightingResponse getSightingById(Long id) {
        Sighting sighting = sightingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sighting", "id", id));
        return mapToSightingResponse(sighting);
    }

    @Transactional
    public SightingResponse createSighting(SightingRequest sightingRequest, String currentUsername) {
        User user = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", currentUsername));

        Sighting sighting = new Sighting();
        sighting.setUser(user);
        sighting.setSpecies(sightingRequest.getSpecies());
        sighting.setCategory(sightingRequest.getCategory());
        sighting.setSeenAt(sightingRequest.getSeenAt());
        sighting.setLatitude(sightingRequest.getLatitude());
        sighting.setLongitude(sightingRequest.getLongitude());

        return mapToSightingResponse(sightingRepository.save(sighting));
    }

    @Transactional
    @CachePut(value = "sightings", key = "#id")
    public SightingResponse updateSighting(Long id, SightingRequest sightingRequest, String currentUsername) {
        Sighting sighting = sightingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sighting", "id", id));

        if (!currentUserIsAdminOrManager() && !sighting.getUser().getUsername().equals(currentUsername)) {
            throw new AccessDeniedException("你沒有權限修改此紀錄");
        }

        sighting.setSpecies(sightingRequest.getSpecies());
        sighting.setCategory(sightingRequest.getCategory());
        sighting.setSeenAt(sightingRequest.getSeenAt());
        sighting.setLatitude(sightingRequest.getLatitude());
        sighting.setLongitude(sightingRequest.getLongitude());

        return mapToSightingResponse(sightingRepository.save(sighting));
    }

    @Transactional
    @CacheEvict(value = "sightings", key = "#id")
    public void deleteSighting(Long id, String currentUsername) {
        Sighting sighting = sightingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sighting", "id", id));

        if (!currentUserIsAdminOrManager() && !sighting.getUser().getUsername().equals(currentUsername)) {
            throw new AccessDeniedException("你沒有權限刪除此紀錄");
        }

        sightingRepository.delete(sighting);
    }

    private SightingResponse mapToSightingResponse(Sighting sighting) {
        SightingResponse response = new SightingResponse();
        response.setId(sighting.getId());
        response.setSpecies(sighting.getSpecies());
        response.setCategory(sighting.getCategory());
        response.setPhotoUrl(sighting.getPhotoUrl());
        response.setSeenAt(sighting.getSeenAt());
        response.setLatitude(sighting.getLatitude());
        response.setLongitude(sighting.getLongitude());
        response.setCreatedAt(sighting.getCreatedAt());

        response.setUser(new UserSummary(
                sighting.getUser().getId(),
                sighting.getUser().getUsername()
        ));

        response.setCommentCount(commentRepository.countBySightingId(sighting.getId()));
        response.setLikeCount(likeRepository.countByIdSightingId(sighting.getId()));

        return response;
    }

    private boolean currentUserIsAdminOrManager() {
        var authentication = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .map(org.springframework.security.core.GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_ADMIN") || role.equals("ROLE_MANAGER"));
    }
}
