package com.stockflow.catalog.category.controller;

import com.stockflow.catalog.category.dto.CategoryResponse;
import com.stockflow.catalog.category.dto.CreateCategoryRequest;
import com.stockflow.catalog.category.dto.UpdateCategoryRequest;
import com.stockflow.catalog.category.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    // CREATE
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse createCategory(
            @Valid @RequestBody CreateCategoryRequest request) {

        return categoryService.createCategory(request);
    }

    // GET ALL
    private static final int MAX_PAGE_SIZE = 100;
    private static final Set<String> SORTABLE_FIELDS = Set.of(
            "name", "description", "active", "createdAt", "updatedAt"
    );

    @GetMapping
    public Page<CategoryResponse> getAllCategories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "ASC") String direction) {

        int safePage = Math.max(page, 0);
        int safeSize = size <= 0 ? 10 : Math.min(size, MAX_PAGE_SIZE);

        String sortProperty = SORTABLE_FIELDS.contains(sort)
                ? sort
                : "name";

        Sort.Direction sortDirection;
        try {
            sortDirection = Sort.Direction.valueOf(direction.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            sortDirection = Sort.Direction.ASC;
        }

        Pageable pageable = PageRequest.of(
                safePage,
                safeSize,
                Sort.by(sortDirection, sortProperty)
        );

        return categoryService.getAllCategories(pageable);
    }

    // GET BY ID
    @GetMapping("/{id}")
    public CategoryResponse getCategoryById(
            @PathVariable UUID id) {

        return categoryService.getCategoryById(id);
    }

    // UPDATE
    @PutMapping("/{id}")
    public CategoryResponse updateCategory(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCategoryRequest request) {

        return categoryService.updateCategory(id, request);
    }

    // DEACTIVATE
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateCategory(@PathVariable UUID id) {

        categoryService.deactivateCategory(id);
    }

    // REACTIVATE
    @PatchMapping("/{id}/activate")
    public CategoryResponse activateCategory(@PathVariable UUID id) {

        return categoryService.activateCategory(id);
    }
}