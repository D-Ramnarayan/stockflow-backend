package com.stockflow.catalog.category.service;

import com.stockflow.common.exception.ConflictException;
import com.stockflow.common.exception.ResourceNotFoundException;
import com.stockflow.catalog.category.dto.CategoryResponse;
import com.stockflow.catalog.category.dto.CreateCategoryRequest;
import com.stockflow.catalog.category.dto.UpdateCategoryRequest;
import com.stockflow.catalog.category.entity.Category;
import com.stockflow.catalog.category.mapper.CategoryMapper;
import com.stockflow.catalog.category.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    // CREATE
    @Transactional
    public CategoryResponse createCategory(CreateCategoryRequest request) {

        String categoryName = request.name().trim();

        if (categoryRepository.existsByNameIgnoreCase(categoryName)) {
            throw new ConflictException(
                    "Category already exists with name: " + categoryName
            );
        }

        Category category = categoryMapper.toEntity(request);
        category.setName(categoryName);

        Category savedCategory = categoryRepository.save(category);

        return categoryMapper.toResponse(savedCategory);
    }

    // GET ALL (database-level pagination)
    public Page<CategoryResponse> getAllCategories(Pageable pageable) {
        return categoryRepository.findAll(pageable)
                .map(categoryMapper::toResponse);
    }

    // GET BY ID
    public CategoryResponse getCategoryById(UUID id) {

        Category category = findCategoryById(id);

        return categoryMapper.toResponse(category);
    }

    // UPDATE
    @Transactional
    public CategoryResponse updateCategory(
            UUID id,
            UpdateCategoryRequest request) {

        Category category = findCategoryById(id);

        String categoryName = request.name().trim();

        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(
                categoryName, id)) {

            throw new ConflictException(
                    "Another category already exists with name: "
                            + categoryName
            );
        }

        categoryMapper.updateEntity(request, category);
        category.setName(categoryName);

        Category updatedCategory = categoryRepository.save(category);

        return categoryMapper.toResponse(updatedCategory);
    }

    // SOFT DELETE / DEACTIVATE
    @Transactional
    public void deactivateCategory(UUID id) {

        Category category = findCategoryById(id);

        category.setActive(false);

        categoryRepository.save(category);
    }

    // REACTIVATE
    @Transactional
    public CategoryResponse activateCategory(UUID id) {

        Category category = findCategoryById(id);

        if (category.isActive()) {
            return categoryMapper.toResponse(category);
        }

        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(
                category.getName(), id)) {

            throw new ConflictException(
                    "Another category already exists with name: "
                            + category.getName()
            );
        }

        category.setActive(true);

        Category activatedCategory = categoryRepository.save(category);

        return categoryMapper.toResponse(activatedCategory);
    }

    // REUSABLE LOOKUP
    private Category findCategoryById(UUID id) {

        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Category not found with ID: " + id
                        )
                );
    }
}