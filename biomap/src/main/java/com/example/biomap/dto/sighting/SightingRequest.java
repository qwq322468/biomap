package com.example.biomap.dto.sighting;

import com.example.biomap.entity.AnimalCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;
import java.math.BigDecimal;

//新增或更新
@Data
public class SightingRequest {
    @NotBlank(message = "物種不得為空")
    private String species;

    @NotNull(message = "分類不得為空")
    private AnimalCategory category;

    @NotNull(message = "目擊時間不得為空")
    private LocalDateTime seenAt;

    @NotNull(message = "緯度不得為空")
    private BigDecimal latitude;

    @NotNull(message = "經度不得為空")
    private BigDecimal longitude;
}
