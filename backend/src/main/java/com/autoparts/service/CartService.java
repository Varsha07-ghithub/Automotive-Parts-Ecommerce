package com.autoparts.service;

import com.autoparts.dto.Dtos.CartItemResponse;
import com.autoparts.dto.Dtos.CartResponse;
import com.autoparts.entity.Cart;
import com.autoparts.entity.CartItem;
import com.autoparts.entity.Product;
import com.autoparts.entity.User;
import com.autoparts.exception.BadRequestException;
import com.autoparts.exception.ResourceNotFoundException;
import com.autoparts.repository.CartRepository;
import com.autoparts.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/** Shopping cart logic: add, change quantity, remove, clear and total price. */
@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public CartResponse getCart(User user) {
        return toResponse(getOrCreateCart(user));
    }

    @Transactional
    public CartResponse addItem(User user, Long productId, int quantity) {
        Cart cart = getOrCreateCart(user);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found."));

        CartItem item = findItem(cart, productId);
        int newQuantity = (item == null ? 0 : item.getQuantity()) + quantity;
        checkStock(product, newQuantity);

        if (item == null) {
            item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(newQuantity);
            cart.getItems().add(item);
        } else {
            item.setQuantity(newQuantity);
        }
        cartRepository.save(cart);
        return toResponse(cart);
    }

    @Transactional
    public CartResponse updateQuantity(User user, Long productId, int quantity) {
        Cart cart = getOrCreateCart(user);
        CartItem item = findItem(cart, productId);
        if (item == null) {
            throw new ResourceNotFoundException("This product is not in your cart.");
        }
        if (quantity < 1) {
            cart.getItems().remove(item);
        } else {
            checkStock(item.getProduct(), quantity);
            item.setQuantity(quantity);
        }
        cartRepository.save(cart);
        return toResponse(cart);
    }

    @Transactional
    public CartResponse removeItem(User user, Long productId) {
        Cart cart = getOrCreateCart(user);
        cart.getItems().removeIf(i -> i.getProduct().getId().equals(productId));
        cartRepository.save(cart);
        return toResponse(cart);
    }

    @Transactional
    public CartResponse clear(User user) {
        Cart cart = getOrCreateCart(user);
        cart.getItems().clear();
        cartRepository.save(cart);
        return toResponse(cart);
    }

    // ---------------- Helpers ----------------

    private Cart getOrCreateCart(User user) {
        return cartRepository.findByUser(user).orElseGet(() -> {
            Cart cart = new Cart();
            cart.setUser(user);
            return cartRepository.save(cart);
        });
    }

    private CartItem findItem(Cart cart, Long productId) {
        return cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst()
                .orElse(null);
    }

    private void checkStock(Product product, int wanted) {
        if (wanted > product.getStockQuantity()) {
            throw new BadRequestException("Only " + product.getStockQuantity()
                    + " unit(s) of \"" + product.getName() + "\" are in stock.");
        }
    }

    private CartResponse toResponse(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream().map(i -> {
            Product p = i.getProduct();
            BigDecimal subtotal = p.getPrice().multiply(BigDecimal.valueOf(i.getQuantity()));
            return new CartItemResponse(p.getId(), p.getName(), p.getImageUrl(), p.getPrice(),
                    i.getQuantity(), subtotal, p.getStockQuantity());
        }).toList();

        int totalItems = items.stream().mapToInt(CartItemResponse::quantity).sum();
        BigDecimal total = items.stream().map(CartItemResponse::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(items, totalItems, total);
    }
}
