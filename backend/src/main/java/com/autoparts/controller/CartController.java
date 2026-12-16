package com.autoparts.controller;

import com.autoparts.dto.Dtos.CartItemRequest;
import com.autoparts.dto.Dtos.CartResponse;
import com.autoparts.service.AuthService;
import com.autoparts.service.CartService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Logged-in users only:
 *   GET    /api/cart
 *   POST   /api/cart/items                 body: {productId, quantity}
 *   PUT    /api/cart/items/{productId}?quantity=N
 *   DELETE /api/cart/items/{productId}
 *   DELETE /api/cart
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;
    private final AuthService authService;

    public CartController(CartService cartService, AuthService authService) {
        this.cartService = cartService;
        this.authService = authService;
    }

    @GetMapping
    public CartResponse getCart(Authentication auth) {
        return cartService.getCart(authService.getCurrentUser(auth));
    }

    @PostMapping("/items")
    public CartResponse addItem(Authentication auth, @Valid @RequestBody CartItemRequest request) {
        return cartService.addItem(authService.getCurrentUser(auth), request.productId(), request.quantity());
    }

    @PutMapping("/items/{productId}")
    public CartResponse updateQuantity(Authentication auth, @PathVariable Long productId,
                                       @RequestParam int quantity) {
        return cartService.updateQuantity(authService.getCurrentUser(auth), productId, quantity);
    }

    @DeleteMapping("/items/{productId}")
    public CartResponse removeItem(Authentication auth, @PathVariable Long productId) {
        return cartService.removeItem(authService.getCurrentUser(auth), productId);
    }

    @DeleteMapping
    public CartResponse clear(Authentication auth) {
        return cartService.clear(authService.getCurrentUser(auth));
    }
}
