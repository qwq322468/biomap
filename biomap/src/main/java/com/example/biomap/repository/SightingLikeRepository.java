package com.example.biomap.repository;

import com.example.biomap.entity.SightingLike;
import com.example.biomap.entity.SightingLikeId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SightingLikeRepository extends JpaRepository<SightingLike, SightingLikeId> {

    long countByIdSightingId(Long sightingId);

    Optional<SightingLike> findById(SightingLikeId id);
}

