package com.autoparts.service;

import com.autoparts.dto.Dtos.CategoryResponse;
import com.autoparts.dto.Dtos.ProductRequest;
import com.autoparts.dto.Dtos.ProductResponse;
import com.autoparts.entity.Category;
import com.autoparts.entity.Product;
import com.autoparts.entity.Vehicle;
import com.autoparts.exception.BadRequestException;
import com.autoparts.exception.ResourceNotFoundException;
import com.autoparts.repository.*;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Product catalogue: browsing, searching, filtering and admin add/edit/delete. */
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final VehicleRepository vehicleRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderItemRepository orderItemRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository,
                          VehicleRepository vehicleRepository, CartItemRepository cartItemRepository,
                          OrderItemRepository orderItemRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.vehicleRepository = vehicleRepository;
        this.cartItemRepository = cartItemRepository;
        this.orderItemRepository = orderItemRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getCategories() {
        return categoryRepository.findAll(Sort.by("id")).stream()
                .map(c -> new CategoryResponse(c.getId(), c.getName(), c.getDescription()))
                .toList();
    }

    /**
     * Search + filter. Every parameter is optional.
     * If a vehicle make is given, only parts compatible with that vehicle are returned.
     */
    @Transactional(readOnly = true)
    public List<ProductResponse> search(String search, Long categoryId, String make, String model, Integer year) {
        List<Product> base;
        if (make != null && !make.isBlank()) {
            List<Vehicle> vehicles;
            if (model != null && !model.isBlank() && year != null) {
                vehicles = vehicleRepository.findByMakeAndModelAndModelYear(make, model, year);
            } else if (model != null && !model.isBlank()) {
                vehicles = vehicleRepository.findByMakeAndModel(make, model);
            } else {
                vehicles = vehicleRepository.findByMake(make);
            }
            if (vehicles.isEmpty()) {
                return List.of();
            }
            base = productRepository.findCompatible(vehicles.stream().map(Vehicle::getId).toList());
        } else {
            base = productRepository.findAll(Sort.by("name"));
        }

        String term = search == null ? "" : search.trim().toLowerCase();
        return base.stream()
                .filter(p -> term.isEmpty() || p.getName().toLowerCase().contains(term))
                .filter(p -> categoryId == null || p.getCategory().getId().equals(categoryId))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getFeatured() {
        return productRepository.findByFeaturedTrueOrderByName().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        return toResponse(findProduct(id));
    }

    // ---------------- Admin operations ----------------

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Product product = new Product();
        applyRequest(product, request, true);
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findProduct(id);
        applyRequest(product, request, false);
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        Product product = findProduct(id);
        if (orderItemRepository.existsByProductId(id)) {
            throw new BadRequestException(
                    "This product is part of existing orders and cannot be deleted. Set its stock to 0 instead.");
        }
        cartItemRepository.deleteByProductId(id);
        productRepository.delete(product);
    }

    // ---------------- Helpers ----------------

    private void applyRequest(Product product, ProductRequest r, boolean isNew) {
        Category category = categoryRepository.findById(r.categoryId())
                .orElseThrow(() -> new BadRequestException("Selected category does not exist."));
        product.setName(r.name().trim());
        product.setDescription(r.description());
        product.setPrice(r.price());
        product.setStockQuantity(r.stockQuantity());
        product.setImageUrl(r.imageUrl() == null || r.imageUrl().isBlank() ? null : r.imageUrl().trim());
        product.setFeatured(Boolean.TRUE.equals(r.featured()));
        product.setCategory(category);

        if (Boolean.TRUE.equals(r.universalFit())) {
            product.setCompatibleVehicles(new HashSet<>(vehicleRepository.findAll()));
        } else if (r.vehicleIds() != null) {
            Set<Vehicle> vehicles = new HashSet<>(vehicleRepository.findAllById(r.vehicleIds()));
            product.setCompatibleVehicles(vehicles);
        } else if (isNew) {
            product.setCompatibleVehicles(new HashSet<>());
        }
        // On update with no vehicle info, the existing compatibility is kept unchanged.
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id " + id));
    }

    private ProductResponse toResponse(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getDescription(), p.getPrice(),
                p.getStockQuantity(), p.getImageUrl(), p.isFeatured(),
                p.getCategory().getId(), p.getCategory().getName());
    }
}
