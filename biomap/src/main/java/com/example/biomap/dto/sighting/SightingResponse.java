package com.example.biomap.dto.sighting;

import com.example.biomap.dto.user.UserSummary;
import com.example.biomap.entity.AnimalCategory;
import lombok.Data;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.io.Serializable;

//回應單筆或多筆目擊紀錄
@Data
public class SightingResponse implements Serializable {
    private Long id;
    private String species;
    private AnimalCategory category;
    private String photoUrl;
    private LocalDateTime seenAt;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private LocalDateTime createdAt;
    private UserSummary user;
    private long commentCount;
    private long likeCount;
}
