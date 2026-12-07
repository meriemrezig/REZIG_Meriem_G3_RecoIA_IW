package com.recoia.interaction.controller;

import com.recoia.interaction.dto.FeedbackRequest;
import com.recoia.interaction.dto.FeedbackResponse;
import com.recoia.interaction.dto.MyInteractionsResponse;
import com.recoia.interaction.dto.RatingRequest;
import com.recoia.interaction.dto.RatingResponse;
import com.recoia.interaction.dto.RatingSummaryResponse;
import com.recoia.interaction.service.InteractionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Interactions de l'étudiant connecté (identifié par son jeton, jamais par un paramètre). */
@RestController
@RequestMapping("/api/interactions")
@RequiredArgsConstructor
public class InteractionController {

    private final InteractionService service;

    @GetMapping("/me")
    public MyInteractionsResponse mine(@AuthenticationPrincipal Jwt jwt) {
        return service.myInteractions(userId(jwt));
    }

    @GetMapping("/ratings/{formationId}/summary")
    public RatingSummaryResponse summary(@PathVariable long formationId) {
        return service.ratingSummary(formationId);
    }

    @PostMapping("/consultations/{formationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void view(@AuthenticationPrincipal Jwt jwt, @PathVariable long formationId) {
        service.recordConsultation(userId(jwt), formationId);
    }

    @PutMapping("/ratings/{formationId}")
    public RatingResponse rate(@AuthenticationPrincipal Jwt jwt, @PathVariable long formationId,
                               @Valid @RequestBody RatingRequest request) {
        return service.rate(userId(jwt), formationId, request.score(), request.comment());
    }

    @DeleteMapping("/ratings/{formationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unrate(@AuthenticationPrincipal Jwt jwt, @PathVariable long formationId) {
        service.deleteRating(userId(jwt), formationId);
    }

    @PutMapping("/favorites/{formationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addFavorite(@AuthenticationPrincipal Jwt jwt, @PathVariable long formationId) {
        service.addFavorite(userId(jwt), formationId);
    }

    @DeleteMapping("/favorites/{formationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFavorite(@AuthenticationPrincipal Jwt jwt, @PathVariable long formationId) {
        service.removeFavorite(userId(jwt), formationId);
    }

    @PutMapping("/feedbacks/{formationId}")
    public FeedbackResponse feedback(@AuthenticationPrincipal Jwt jwt, @PathVariable long formationId,
                                     @Valid @RequestBody FeedbackRequest request) {
        return service.giveFeedback(userId(jwt), formationId, request.liked());
    }

    @DeleteMapping("/feedbacks/{formationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFeedback(@AuthenticationPrincipal Jwt jwt, @PathVariable long formationId) {
        service.deleteFeedback(userId(jwt), formationId);
    }

    private static long userId(Jwt jwt) {
        return Long.parseLong(jwt.getSubject());
    }
}
