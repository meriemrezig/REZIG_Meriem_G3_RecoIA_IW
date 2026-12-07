package com.recoia.catalog.dto;

import java.util.List;

/** Format de pagination stable, indépendant des classes internes de Spring Data. */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
}
