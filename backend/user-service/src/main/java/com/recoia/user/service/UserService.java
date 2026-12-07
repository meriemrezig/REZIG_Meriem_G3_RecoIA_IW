package com.recoia.user.service;

import com.recoia.user.dto.PasswordChangeRequest;
import com.recoia.user.dto.ProfileUpdateRequest;
import com.recoia.user.dto.UserResponse;
import com.recoia.user.entity.Role;
import com.recoia.user.entity.User;
import com.recoia.user.exception.ApiException;
import com.recoia.user.mapper.UserMapper;
import com.recoia.user.repository.UserRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper mapper;

    @Transactional(readOnly = true)
    public UserResponse getById(long id) {
        return mapper.toResponse(find(id));
    }

    @Transactional(readOnly = true)
    public UserResponse getStudent(long id) {
        User user = find(id);
        if (user.getRole() != Role.ETUDIANT) {
            throw ApiException.notFound("Étudiant introuvable");
        }
        return mapper.toResponse(user);
    }

    @Transactional
    public UserResponse updateProfile(long id, ProfileUpdateRequest request) {
        User user = find(id);
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setLevel(request.level());
        user.setFieldOfStudy(request.fieldOfStudy());
        user.setAcademicBackground(request.academicBackground());
        user.setGoal(request.goal());
        user.setPreferredModality(request.preferredModality());
        user.setMaxDurationHours(request.maxDurationHours());
        replace(user.getSkills(), request.skills());
        replace(user.getInterests(), request.interests());
        replace(user.getPreferredCategories(), request.preferredCategories());
        return mapper.toResponse(user);
    }

    @Transactional
    public void changePassword(long id, PasswordChangeRequest request) {
        User user = find(id);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw ApiException.badRequest("Le mot de passe actuel est incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
    }

    @Transactional(readOnly = true)
    public List<Long> activeStudentIds() {
        return users.findActiveIdsByRole(Role.ETUDIANT);
    }

    @Transactional(readOnly = true)
    public long countStudents() {
        return users.countByRoleAndActiveTrue(Role.ETUDIANT);
    }

    /** Supprime les espaces superflus, les valeurs vides et les doublons (sans tenir compte de la casse). */
    static Set<String> clean(Set<String> values) {
        if (values == null) {
            return new LinkedHashSet<>();
        }
        Set<String> seen = new java.util.HashSet<>();
        return values.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(v -> !v.isEmpty() && seen.add(v.toLowerCase()))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private static void replace(Set<String> target, Set<String> values) {
        target.clear();
        target.addAll(clean(values));
    }

    private User find(long id) {
        return users.findById(id).orElseThrow(() -> ApiException.notFound("Utilisateur introuvable"));
    }
}
