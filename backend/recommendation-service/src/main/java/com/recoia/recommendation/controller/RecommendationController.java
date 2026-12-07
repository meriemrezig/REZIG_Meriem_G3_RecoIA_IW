package com.recoia.recommendation.controller;

import com.recoia.recommendation.dto.HistoryEntryResponse;
import com.recoia.recommendation.dto.RecommendationListResponse;
import com.recoia.recommendation.dto.RecommendationResponse;
import com.recoia.recommendation.dto.RefreshReport;
import com.recoia.recommendation.service.RecommendationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService service;

    @GetMapping("/me")
    public RecommendationListResponse mine(@AuthenticationPrincipal Jwt jwt,
                                           @RequestParam(defaultValue = "12") int limit) {
        return service.recommend(Long.parseLong(jwt.getSubject()), limit);
    }

    @GetMapping("/me/history")
    public List<HistoryEntryResponse> history(@AuthenticationPrincipal Jwt jwt) {
        return service.history(Long.parseLong(jwt.getSubject()));
    }

    @GetMapping("/similar/{formationId}")
    public List<RecommendationResponse> similar(@PathVariable long formationId,
                                                @RequestParam(defaultValue = "3") int limit) {
        return service.similar(formationId, limit);
    }

    @PostMapping("/admin/refresh")
    public RefreshReport refreshAll() {
        return service.refreshAll();
    }
}
