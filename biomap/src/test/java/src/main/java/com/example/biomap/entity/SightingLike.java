package src.main.java.com.example.biomap.entity;

import com.example.biomap.entity.SightingLikeId;
import com.example.biomap.entity.User;
import com.example.biomap.entity.Sighting;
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
    @MapsId("userId") // 將此關聯映射到複合主鍵的 userId 欄位
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("sightingId") // 將此關聯映射到複合主鍵的 sightingId 欄位
    @JoinColumn(name = "sighting_id")
    private Sighting sighting;
}

