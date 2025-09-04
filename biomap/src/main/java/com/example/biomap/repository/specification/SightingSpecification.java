package com.example.biomap.repository.specification;

import com.example.biomap.entity.Sighting;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

//用於動態建構 Sighting 查詢條件
public class SightingSpecification {

    //依物種名稱查詢的 Specification
    public static Specification<Sighting> withSpecies(String species) {
        return (root, query, criteriaBuilder) -> {
            if (StringUtils.hasText(species)) {
                // 模糊查詢
                return criteriaBuilder.like(criteriaBuilder.lower(root.get("species")), "%" + species.toLowerCase() + "%");
            }
            return null;
        };
    }

    //依日期區間查詢
    public static Specification<Sighting> withDateRange(LocalDateTime from, LocalDateTime to) {
        return (root, query, criteriaBuilder) -> {
            if (from != null && to != null) {
                return criteriaBuilder.between(root.get("seenAt"), from, to);
            }
            if (from != null) {
                return criteriaBuilder.greaterThanOrEqualTo(root.get("seenAt"), from);
            }
            if (to != null) {
                return criteriaBuilder.lessThanOrEqualTo(root.get("seenAt"), to);
            }
            return null;
        };
    }
}
