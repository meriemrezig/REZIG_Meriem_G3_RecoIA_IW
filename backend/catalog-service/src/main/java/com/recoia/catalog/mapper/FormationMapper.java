package com.recoia.catalog.mapper;

import com.recoia.catalog.dto.CategoryResponse;
import com.recoia.catalog.dto.FormationResponse;
import com.recoia.catalog.entity.Category;
import com.recoia.catalog.entity.Formation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FormationMapper {

    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    FormationResponse toResponse(Formation formation);

    CategoryResponse toResponse(Category category);
}
