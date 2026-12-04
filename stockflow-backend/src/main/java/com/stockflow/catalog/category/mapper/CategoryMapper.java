package com.stockflow.catalog.category.mapper;

import com.stockflow.catalog.category.dto.CategoryResponse;
import com.stockflow.catalog.category.dto.CreateCategoryRequest;
import com.stockflow.catalog.category.dto.UpdateCategoryRequest;
import com.stockflow.catalog.category.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    CategoryResponse toResponse(Category category);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Category toEntity(CreateCategoryRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(
            UpdateCategoryRequest request,
            @MappingTarget Category category
    );
}