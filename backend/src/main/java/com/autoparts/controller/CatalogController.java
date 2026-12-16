package com.autoparts.controller;

import com.autoparts.dto.Dtos.CategoryResponse;
import com.autoparts.dto.Dtos.ProductResponse;
import com.autoparts.service.ProductService;
import com.autoparts.service.VehicleService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Public (no login needed) product catalogue endpoints:
 *   GET /api/categories
 *   GET /api/products?search=&categoryId=&make=&model=&year=
 *   GET /api/products/featured
 *   GET /api/products/{id}
 *   GET /api/vehicles/makes | /models?make= | /years?make=&model=
 */
@RestController
@RequestMapping("/api")
public class CatalogController {

    private final ProductService productService;
    private final VehicleService vehicleService;

    public CatalogController(ProductService productService, VehicleService vehicleService) {
        this.productService = productService;
        this.vehicleService = vehicleService;
    }

    @GetMapping("/categories")
    public List<CategoryResponse> categories() {
        return productService.getCategories();
    }

    @GetMapping("/products")
    public List<ProductResponse> products(@RequestParam(required = false) String search,
                                          @RequestParam(required = false) Long categoryId,
                                          @RequestParam(required = false) String make,
                                          @RequestParam(required = false) String model,
                                          @RequestParam(required = false) Integer year) {
        return productService.search(search, categoryId, make, model, year);
    }

    @GetMapping("/products/featured")
    public List<ProductResponse> featured() {
        return productService.getFeatured();
    }

    @GetMapping("/products/{id}")
    public ProductResponse product(@PathVariable Long id) {
        return productService.getById(id);
    }

    @GetMapping("/vehicles/makes")
    public List<String> makes() {
        return vehicleService.getMakes();
    }

    @GetMapping("/vehicles/models")
    public List<String> models(@RequestParam String make) {
        return vehicleService.getModels(make);
    }

    @GetMapping("/vehicles/years")
    public List<Integer> years(@RequestParam String make, @RequestParam String model) {
        return vehicleService.getYears(make, model);
    }
}
