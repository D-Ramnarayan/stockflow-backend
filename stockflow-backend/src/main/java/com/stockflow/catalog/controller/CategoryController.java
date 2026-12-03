package com.stockflow.catalog.controller;

import com.stockflow.catalog.dto.CategoryResponse;
import com.stockflow.catalog.dto.CreateCategoryRequest;
import com.stockflow.catalog.dto.UpdateCategoryRequest;
import com.stockflow.catalog.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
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
    @GetMapping
    public List<CategoryResponse> getAllCategories() {

        return categoryService.getAllCategories();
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