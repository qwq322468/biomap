package com.example.biomap.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sightings")

@Getter
@Setter
@ToString(exclude = {"comments", "likes"})
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Sighting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String species;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AnimalCategory category;

    @Column(name = "photo_url")
    private String photoUrl;

    @Column(name = "seen_at", nullable = false)
    private LocalDateTime seenAt;

    @Column(nullable = false, precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(nullable = false, precision = 11, scale = 8)
    private BigDecimal longitude;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    @Builder.Default
    @OneToMany(mappedBy = "sighting", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Comment> comments = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "sighting", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SightingLike> likes = new ArrayList<>();


    public void addComment(Comment comment) {
        this.comments.add(comment);
        comment.setSighting(this);
    }

    public void removeComment(Comment comment) {
        this.comments.remove(comment);
        comment.setSighting(null);
    }

    public void addLike(SightingLike like) {
        this.likes.add(like);
        like.setSighting(this);
    }

    public void removeLike(SightingLike like) {
        this.likes.remove(like);
        like.setSighting(null);
    }
}