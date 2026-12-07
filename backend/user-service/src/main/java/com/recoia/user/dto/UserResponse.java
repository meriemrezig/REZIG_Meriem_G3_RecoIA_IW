package com.recoia.user.dto;

import com.recoia.user.entity.Level;
import com.recoia.user.entity.Modality;
import com.recoia.user.entity.Role;
import java.time.Instant;
import java.util.List;

/** Vue publique d'un compte : le mot de passe (même haché) n'en fait jamais partie. */
public record UserResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        Role role,
        Level level,
        String fieldOfStudy,
        String academicBackground,
        String goal,
        Modality preferredModality,
        Integer maxDurationHours,
        List<String> skills,
        List<String> interests,
        List<String> preferredCategories,
        Instant createdAt) {
}
