package com.stockflow.catalog.product.service;

import com.stockflow.catalog.category.entity.Category;
import com.stockflow.catalog.category.repository.CategoryRepository;
import com.stockflow.catalog.product.dto.CreateProductRequest;
import com.stockflow.catalog.product.dto.ProductResponse;
import com.stockflow.catalog.product.dto.UpdateProductRequest;
import com.stockflow.catalog.product.entity.Product;
import com.stockflow.catalog.product.mapper.ProductMapper;
import com.stockflow.catalog.product.repository.ProductRepository;
import com.stockflow.common.exception.ConflictException;
import com.stockflow.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        String name = request.name().trim();
        String sku = request.sku().trim();

        if (productRepository.existsBySkuIgnoreCase(sku)) {
            throw new ConflictException("Product already exists with SKU: " + sku);
        }

        Category category = findActiveCategory(request.categoryId());

        Product product = productMapper.toEntity(request);
        product.setName(name);
        product.setSku(sku);
        product.setCategory(category);

        return productMapper.toResponse(productRepository.save(product));
    }

    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        return productRepository.findAllByActiveTrue(pageable)
                .map(productMapper::toResponse);
    }

    public ProductResponse getProductById(UUID id) {
        return productMapper.toResponse(findActiveProductById(id));
    }

    @Transactional
    public ProductResponse updateProduct(UUID id, UpdateProductRequest request) {
        Product product = findProductById(id);
        String name = request.name().trim();
        String sku = request.sku().trim();

        if (productRepository.existsBySkuIgnoreCaseAndIdNot(sku, id)) {
            throw new ConflictException("Another product already exists with SKU: " + sku);
        }

        Category category = findActiveCategory(request.categoryId());

        productMapper.updateEntity(request, product);
        product.setName(name);
        product.setSku(sku);
        product.setCategory(category);

        return productMapper.toResponse(productRepository.save(product));
    }

    @Transactional
    public void deactivateProduct(UUID id) {
        Product product = findProductById(id);
        product.setActive(false);
        productRepository.save(product);
    }

    @Transactional
    public ProductResponse activateProduct(UUID id) {
        Product product = findProductById(id);

        if (product.isActive()) {
            return productMapper.toResponse(product);
        }

        if (productRepository.existsBySkuIgnoreCaseAndIdNot(product.getSku(), id)) {
            throw new ConflictException("Another product already exists with SKU: " + product.getSku());
        }

        if (!product.getCategory().isActive()) {
            throw new ConflictException("Cannot reactivate product because its category is inactive");
        }

        product.setActive(true);
        return productMapper.toResponse(productRepository.save(product));
    }

    public Page<ProductResponse> searchProducts(String keyword, UUID categoryId, Pageable pageable) {
        return productRepository.searchActiveProducts(keyword, categoryId, pageable)
                .map(productMapper::toResponse);
    }

    private Product findProductById(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
    }

    private Product findActiveProductById(UUID id) {
        return productRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Active product not found with ID: " + id));
    }

    private Category findActiveCategory(UUID categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + categoryId));

        if (!category.isActive()) {
            throw new ConflictException("Category is inactive: " + categoryId);
        }
        return category;
    }
}
