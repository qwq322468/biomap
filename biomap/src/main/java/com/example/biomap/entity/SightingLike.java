package com.example.biomap.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "sighting_likes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SightingLike {

    @EmbeddedId
    private SightingLikeId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("userId") // 關聯映射到複合主鍵的 userId
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("sightingId") // 關聯映射到複合主鍵的 sightingId
    @JoinColumn(name = "sighting_id")
    private Sighting sighting;
}
