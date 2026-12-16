package com.autoparts.controller;

import com.autoparts.dto.Dtos.OrderRequest;
import com.autoparts.dto.Dtos.OrderResponse;
import com.autoparts.service.AuthService;
import com.autoparts.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Logged-in users only:
 *   POST /api/orders              place an order from the cart
 *   GET  /api/orders              my order history
 *   PUT  /api/orders/{id}/cancel  cancel my order (before it is shipped)
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final AuthService authService;

    public OrderController(OrderService orderService, AuthService authService) {
        this.orderService = orderService;
        this.authService = authService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse placeOrder(Authentication auth, @Valid @RequestBody OrderRequest request) {
        return orderService.placeOrder(authService.getCurrentUser(auth), request);
    }

    @GetMapping
    public List<OrderResponse> myOrders(Authentication auth) {
        return orderService.getOrdersForUser(authService.getCurrentUser(auth));
    }

    @PutMapping("/{id}/cancel")
    public OrderResponse cancel(Authentication auth, @PathVariable Long id) {
        return orderService.cancelOwnOrder(authService.getCurrentUser(auth), id);
    }
}
