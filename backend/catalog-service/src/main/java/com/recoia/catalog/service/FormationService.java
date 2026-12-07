package com.recoia.catalog.service;

import com.recoia.catalog.dto.FormationFilter;
import com.recoia.catalog.dto.FormationRequest;
import com.recoia.catalog.dto.FormationResponse;
import com.recoia.catalog.dto.HighlightsResponse;
import com.recoia.catalog.dto.PageResponse;
import com.recoia.catalog.entity.Category;
import com.recoia.catalog.entity.Formation;
import com.recoia.catalog.exception.ApiException;
import com.recoia.catalog.mapper.FormationMapper;
import com.recoia.catalog.repository.CategoryRepository;
import com.recoia.catalog.repository.FormationRepository;
import com.recoia.catalog.repository.FormationSpecifications;
import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FormationService {

    private static final int MAX_PAGE_SIZE = 100;

    private final FormationRepository formations;
    private final CategoryRepository categories;
    private final FormationMapper mapper;

    public PageResponse<FormationResponse> search(FormationFilter filter, int page, int size, String sort) {
        PageRequest pageRequest = PageRequest.of(Math.max(page, 0),
                Math.clamp(size, 1, MAX_PAGE_SIZE), toSort(sort));
        Page<Formation> result = formations.findAll(FormationSpecifications.matching(filter), pageRequest);
        return new PageResponse<>(result.map(mapper::toResponse).getContent(), result.getNumber(),
                result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    public FormationResponse get(long id) {
        return mapper.toResponse(findActive(id));
    }

    /** Formations actives parmi les identifiants demandés (favoris, historique...). */
    public List<FormationResponse> getActiveByIds(Collection<Long> ids) {
        return getByIds(ids).stream().filter(FormationResponse::active).toList();
    }

    /** Toutes les formations demandées, archivées comprises (statistiques). */
    public List<FormationResponse> getByIds(Collection<Long> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return formations.findByIdIn(ids).stream().map(mapper::toResponse).toList();
    }

    public List<FormationResponse> allActive() {
        return formations.findByActiveTrueOrderById().stream().map(mapper::toResponse).toList();
    }

    public long countActive() {
        return formations.countByActiveTrue();
    }

    public HighlightsResponse highlights() {
        return new HighlightsResponse(
                countActive(),
                categories.findAll(Sort.by("name")).stream().map(mapper::toResponse).toList(),
                formations.findTop6ByActiveTrueOrderByCreatedAtDescIdDesc().stream()
                        .map(mapper::toResponse).toList());
    }

    @Transactional
    public FormationResponse create(FormationRequest request) {
        Formation formation = new Formation();
        apply(request, formation);
        return mapper.toResponse(formations.save(formation));
    }

    @Transactional
    public FormationResponse update(long id, FormationRequest request) {
        Formation formation = findActive(id);
        apply(request, formation);
        formation.setUpdatedAt(Instant.now());
        return mapper.toResponse(formation);
    }

    @Transactional
    public void delete(long id) {
        Formation formation = findActive(id);
        formation.setActive(false);
        formation.setUpdatedAt(Instant.now());
    }

    private void apply(FormationRequest request, Formation formation) {
        Category category = categories.findById(request.categoryId())
                .orElseThrow(() -> ApiException.badRequest("Catégorie inconnue"));
        formation.setTitle(request.title().trim());
        formation.setDescription(request.description().trim());
        formation.setCategory(category);
        formation.setLevel(request.level());
        formation.setModality(request.modality());
        formation.setDurationHours(request.durationHours());
        formation.setProvider(request.provider().trim());
        formation.setLanguage(request.language().trim());
        formation.setImageUrl(blankToNull(request.imageUrl()));
        formation.setVideoUrl(blankToNull(request.videoUrl()));
        formation.getKeywords().clear();
        formation.getKeywords().addAll(cleanKeywords(request.keywords()));
    }

    private Formation findActive(long id) {
        return formations.findByIdAndActiveTrue(id)
                .orElseThrow(() -> ApiException.notFound("Formation introuvable"));
    }

    static Set<String> cleanKeywords(Collection<String> values) {
        if (values == null) {
            return Set.of();
        }
        return values.stream().map(String::trim).filter(v -> !v.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static Sort toSort(String sort) {
        // liste blanche : le client ne peut pas trier sur une colonne arbitraire
        return switch (sort == null ? "" : sort) {
            case "title" -> Sort.by("title").and(Sort.by("id"));
            case "duration" -> Sort.by("durationHours").and(Sort.by("id"));
            default -> Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id"));
        };
    }
}
