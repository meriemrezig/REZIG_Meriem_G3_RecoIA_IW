package com.recoia.catalog.service;

import com.recoia.catalog.dto.CategoryRequest;
import com.recoia.catalog.dto.CategoryResponse;
import com.recoia.catalog.entity.Category;
import com.recoia.catalog.exception.ApiException;
import com.recoia.catalog.mapper.FormationMapper;
import com.recoia.catalog.repository.CategoryRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categories;
    private final FormationMapper mapper;

    @Transactional(readOnly = true)
    public List<CategoryResponse> all() {
        return categories.findAll(Sort.by("name")).stream().map(mapper::toResponse).toList();
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String name = request.name().trim();
        if (categories.findByNameIgnoreCase(name).isPresent()) {
            throw ApiException.conflict("Cette catégorie existe déjà");
        }
        return mapper.toResponse(categories.save(new Category(name, request.description())));
    }
}
