package com.recoia.user.service;

import com.recoia.user.dto.AuthResponse;
import com.recoia.user.dto.LoginRequest;
import com.recoia.user.dto.RegisterRequest;
import com.recoia.user.entity.Role;
import com.recoia.user.entity.User;
import com.recoia.user.exception.ApiException;
import com.recoia.user.mapper.UserMapper;
import com.recoia.user.repository.UserRepository;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper mapper;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalize(request.email());
        if (users.existsByEmail(email)) {
            throw ApiException.conflict("Un compte existe déjà avec cet email");
        }
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(Role.ETUDIANT);   // un compte administrateur ne peut pas être créé par l'API
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setLevel(request.level());
        user.setFieldOfStudy(request.fieldOfStudy());
        user.setAcademicBackground(request.academicBackground());
        user.setGoal(request.goal());
        user.setPreferredModality(request.preferredModality());
        user.setMaxDurationHours(request.maxDurationHours());
        user.setSkills(UserService.clean(request.skills()));
        user.setInterests(UserService.clean(request.interests()));
        user.setPreferredCategories(UserService.clean(request.preferredCategories()));
        return authenticated(users.save(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        // même message dans tous les cas : on ne révèle pas si l'email existe
        return users.findByEmail(normalize(request.email()))
                .filter(User::isActive)
                .filter(user -> passwordEncoder.matches(request.password(), user.getPasswordHash()))
                .map(this::authenticated)
                .orElseThrow(() -> ApiException.unauthorized("Email ou mot de passe incorrect"));
    }

    private AuthResponse authenticated(User user) {
        JwtService.IssuedToken token = jwtService.issue(user);
        return new AuthResponse(token.value(), token.expiresAt(), mapper.toResponse(user));
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
