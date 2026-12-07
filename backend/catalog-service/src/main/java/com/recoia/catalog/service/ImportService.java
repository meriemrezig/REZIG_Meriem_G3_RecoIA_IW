package com.recoia.catalog.service;

import com.recoia.catalog.dto.ImportReport;
import com.recoia.catalog.entity.Category;
import com.recoia.catalog.entity.Formation;
import com.recoia.catalog.exception.ApiException;
import com.recoia.catalog.repository.CategoryRepository;
import com.recoia.catalog.repository.FormationRepository;
import com.recoia.catalog.util.CsvParser;
import com.recoia.catalog.util.FormationRowParser;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/** Import en masse : les lignes valides sont enregistrées, les autres sont expliquées dans le rapport. */
@Service
@RequiredArgsConstructor
public class ImportService {

    private static final int MAX_ROWS = 1000;

    private final FormationRepository formations;
    private final CategoryRepository categories;
    private final JsonMapper jsonMapper;

    @Transactional
    public ImportReport importFile(MultipartFile file) {
        List<Map<String, Object>> rows = read(file);
        if (rows.isEmpty()) {
            throw ApiException.badRequest("Le fichier ne contient aucune formation");
        }
        if (rows.size() > MAX_ROWS) {
            throw ApiException.badRequest("Import limité à " + MAX_ROWS + " formations");
        }
        List<String> errors = new ArrayList<>();
        Set<String> titles = new HashSet<>();
        int imported = 0;
        for (int i = 0; i < rows.size(); i++) {
            try {
                FormationRowParser.Row row = FormationRowParser.parse(rows.get(i));
                if (!titles.add(row.title().toLowerCase(Locale.ROOT))
                        || formations.existsByTitleIgnoreCaseAndActiveTrue(row.title())) {
                    throw new IllegalArgumentException("formation déjà présente : « " + row.title() + " »");
                }
                formations.save(toEntity(row));
                imported++;
            } catch (IllegalArgumentException e) {
                errors.add("Formation n° " + (i + 1) + " : " + e.getMessage());
            }
        }
        return new ImportReport(rows.size(), imported, rows.size() - imported, errors);
    }

    private List<Map<String, Object>> read(MultipartFile file) {
        String name = String.valueOf(file.getOriginalFilename()).toLowerCase(Locale.ROOT);
        try {
            byte[] content = file.getBytes();
            if (name.endsWith(".csv")) {
                return CsvParser.parse(new String(content, StandardCharsets.UTF_8));
            }
            if (name.endsWith(".json")) {
                List<Map<String, Object>> rows = jsonMapper.readValue(content, new TypeReference<>() {
                });
                if (rows == null || rows.contains(null)) {
                    throw ApiException.badRequest("Le JSON doit être un tableau d'objets");
                }
                return rows;
            }
            throw ApiException.badRequest("Seuls les fichiers .csv et .json sont acceptés");
        } catch (JacksonException e) {
            throw ApiException.badRequest("JSON invalide : un tableau d'objets est attendu");
        } catch (IllegalArgumentException e) {
            throw ApiException.badRequest(e.getMessage());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Formation toEntity(FormationRowParser.Row row) {
        Category category = categories.findByNameIgnoreCase(row.category())
                .orElseGet(() -> categories.save(new Category(row.category(), null)));
        Formation formation = new Formation();
        formation.setTitle(row.title());
        formation.setDescription(row.description());
        formation.setCategory(category);
        formation.setLevel(row.level());
        formation.setModality(row.modality());
        formation.setDurationHours(row.durationHours());
        formation.setProvider(row.provider());
        formation.setLanguage(row.language());
        formation.setImageUrl(row.imageUrl());
        formation.setVideoUrl(row.videoUrl());
        formation.getKeywords().addAll(row.keywords());
        return formation;
    }
}
