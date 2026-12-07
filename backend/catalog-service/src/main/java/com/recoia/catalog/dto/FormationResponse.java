package com.recoia.catalog.dto;

import com.recoia.catalog.entity.Level;
import com.recoia.catalog.entity.Modality;
import java.time.Instant;
import java.util.List;

public record FormationResponse(
        Long id,
        String title,
        String description,
        Long categoryId,
        String categoryName,
        Level level,
        Modality modality,
        int durationHours,
        String provider,
        String language,
        String imageUrl,
        String videoUrl,
        List<String> keywords,
        boolean active,
        Instant createdAt,
        Instant updatedAt) {
}
