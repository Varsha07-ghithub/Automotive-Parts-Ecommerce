package com.autoparts.controller;

import com.autoparts.dto.Dtos.OrderResponse;
import com.autoparts.dto.Dtos.ProductRequest;
import com.autoparts.dto.Dtos.ProductResponse;
import com.autoparts.dto.Dtos.StatusRequest;
import com.autoparts.service.OrderService;
import com.autoparts.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ADMIN only (enforced in SecurityConfig for every URL starting with /api/admin):
 *   POST   /api/admin/products
 *   PUT    /api/admin/products/{id}
 *   DELETE /api/admin/products/{id}
 *   GET    /api/admin/orders
 *   PUT    /api/admin/orders/{id}/status   body: {status}
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final ProductService productService;
    private final OrderService orderService;

    public AdminController(ProductService productService, OrderService orderService) {
        this.productService = productService;
        this.orderService = orderService;
    }

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(@Valid @RequestBody ProductRequest request) {
        return productService.create(request);
    }

    @PutMapping("/products/{id}")
    public ProductResponse updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return productService.update(id, request);
    }

    @DeleteMapping("/products/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Long id) {
        productService.delete(id);
    }

    @GetMapping("/orders")
    public List<OrderResponse> allOrders() {
        return orderService.getAllOrders();
    }

    @PutMapping("/orders/{id}/status")
    public OrderResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return orderService.updateStatus(id, request.status());
    }
}
