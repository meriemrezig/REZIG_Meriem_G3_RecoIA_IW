package com.recoia.catalog.controller;

import com.recoia.catalog.dto.FormationFilter;
import com.recoia.catalog.dto.FormationRequest;
import com.recoia.catalog.dto.FormationResponse;
import com.recoia.catalog.dto.PageResponse;
import com.recoia.catalog.entity.Level;
import com.recoia.catalog.entity.Modality;
import com.recoia.catalog.service.FormationService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Lecture pour tout utilisateur connecté ; écriture réservée à l'administrateur (SecurityConfig). */
@RestController
@RequestMapping("/api/catalog/formations")
@RequiredArgsConstructor
public class FormationController {

    private final FormationService formationService;

    @GetMapping
    public PageResponse<FormationResponse> search(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Level level,
            @RequestParam(required = false) Modality modality,
            @RequestParam(required = false) Integer maxDuration,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "recent") String sort) {
        FormationFilter filter = new FormationFilter(search, categoryId, level, modality, maxDuration);
        return formationService.search(filter, page, size, sort);
    }

    @GetMapping("/by-ids")
    public List<FormationResponse> byIds(@RequestParam List<Long> ids) {
        return formationService.getActiveByIds(ids);
    }

    @GetMapping("/{id}")
    public FormationResponse get(@PathVariable long id) {
        return formationService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FormationResponse create(@Valid @RequestBody FormationRequest request) {
        return formationService.create(request);
    }

    @PutMapping("/{id}")
    public FormationResponse update(@PathVariable long id, @Valid @RequestBody FormationRequest request) {
        return formationService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        formationService.delete(id);
    }
}
