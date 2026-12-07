package com.recoia.catalog.controller;

import com.recoia.catalog.dto.HighlightsResponse;
import com.recoia.catalog.service.FormationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/catalog/public")
@RequiredArgsConstructor
public class PublicController {

    private final FormationService formationService;

    @GetMapping("/highlights")
    public HighlightsResponse highlights() {
        return formationService.highlights();
    }
}
