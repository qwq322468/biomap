package com.example.biomap.service;

import com.example.biomap.entity.Sighting;
import com.example.biomap.entity.SightingLike;
import com.example.biomap.entity.SightingLikeId;
import com.example.biomap.entity.User;
import com.example.biomap.exception.ResourceNotFoundException;
import com.example.biomap.repository.SightingLikeRepository;
import com.example.biomap.repository.SightingRepository;
import com.example.biomap.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class LikeService {

    @Autowired private SightingLikeRepository likeRepository;
    @Autowired private SightingRepository sightingRepository;
    @Autowired private UserRepository userRepository;

    @Transactional
    public void toggleLike(Long sightingId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
        Sighting sighting = sightingRepository.findById(sightingId)
                .orElseThrow(() -> new ResourceNotFoundException("Sighting", "id", sightingId));

        SightingLikeId likeId = new SightingLikeId(user.getId(), sighting.getId());
        Optional<SightingLike> existingLike = likeRepository.findById(likeId);

        if (existingLike.isPresent()) {
            // 如果已按讚，則取消讚
            likeRepository.delete(existingLike.get());
        } else {
            // 如果未按讚，則新增讚
            SightingLike newLike = SightingLike.builder()
                    .id(likeId)
                    .user(user)
                    .sighting(sighting)
                    .build();
            likeRepository.save(newLike);
        }
    }
}