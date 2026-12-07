package com.recoia.recommendation.exception;

import java.time.Instant;
import java.util.Map;

/** Corps JSON renvoyé pour toute erreur. */
public record ApiError(Instant timestamp, int status, String message, Map<String, String> fieldErrors) {

    public static ApiError of(int status, String message) {
        return new ApiError(Instant.now(), status, message, Map.of());
    }
}
