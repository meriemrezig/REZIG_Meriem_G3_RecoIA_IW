package com.recoia.catalog.dto;

import com.recoia.catalog.entity.Level;
import com.recoia.catalog.entity.Modality;

public record FormationFilter(String search, Long categoryId, Level level, Modality modality, Integer maxDuration) {
}
