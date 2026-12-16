package com.autoparts.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTOs (Data Transfer Objects) are the shapes of JSON sent to and from the API.
 * We use them instead of sending database entities directly, so we control exactly
 * what the frontend sees (for example, the password hash is never sent).
 * Records are short Java 17 classes that only hold data.
 */
public final class Dtos {

    private Dtos() {
    }

    // ---------- Requests (JSON coming IN) with validation rules ----------

    public record RegisterRequest(
            @NotBlank(message = "Full name is required")
            @Size(max = 100, message = "Full name must be at most 100 characters")
            String fullName,

            @NotBlank(message = "Email is required")
            @Email(message = "Please enter a valid email address")
            String email,

            @NotBlank(message = "Password is required")
            @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
            String password,

            @Pattern(regexp = "^$|^[0-9+\\- ]{7,15}$", message = "Please enter a valid phone number")
            String phone) {
    }

    public record LoginRequest(
            @NotBlank(message = "Email is required") String email,
            @NotBlank(message = "Password is required") String password) {
    }

    public record ProductRequest(
            @NotBlank(message = "Product name is required") String name,
            String description,
            @NotNull(message = "Price is required")
            @DecimalMin(value = "0.01", message = "Price must be greater than 0")
            BigDecimal price,
            @NotNull(message = "Stock quantity is required")
            @Min(value = 0, message = "Stock cannot be negative")
            Integer stockQuantity,
            String imageUrl,
            Boolean featured,
            @NotNull(message = "Category is required") Long categoryId,
            /** If true, the part is marked as fitting every vehicle in the database. */
            Boolean universalFit,
            /** Optional list of specific vehicle ids this part fits. */
            List<Long> vehicleIds) {
    }

    public record CartItemRequest(
            @NotNull(message = "Product id is required") Long productId,
            @NotNull(message = "Quantity is required")
            @Min(value = 1, message = "Quantity must be at least 1")
            Integer quantity) {
    }

    public record OrderRequest(
            @NotBlank(message = "Shipping address is required")
            @Size(min = 10, max = 500, message = "Please enter a complete shipping address")
            String shippingAddress,
            @NotBlank(message = "Payment method is required") String paymentMethod) {
    }

    public record StatusRequest(@NotBlank(message = "Status is required") String status) {
    }

    // ---------- Responses (JSON going OUT) ----------

    public record UserResponse(Long id, String fullName, String email, String phone, String role) {
    }

    public record AuthResponse(String token, UserResponse user) {
    }

    public record CategoryResponse(Long id, String name, String description) {
    }

    public record ProductResponse(Long id, String name, String description, BigDecimal price,
                                  int stockQuantity, String imageUrl, boolean featured,
                                  Long categoryId, String categoryName) {
    }

    public record CartItemResponse(Long productId, String name, String imageUrl, BigDecimal unitPrice,
                                   int quantity, BigDecimal subtotal, int stockQuantity) {
    }

    public record CartResponse(List<CartItemResponse> items, int totalItems, BigDecimal totalPrice) {
    }

    public record OrderItemResponse(Long productId, String productName, BigDecimal unitPrice,
                                    int quantity, BigDecimal subtotal) {
    }

    public record OrderResponse(Long id, LocalDateTime orderDate, String status, BigDecimal totalAmount,
                                String shippingAddress, String paymentMethod, String paymentStatus,
                                String transactionId, String customerName, String customerEmail,
                                List<OrderItemResponse> items) {
    }

    public record ErrorResponse(String message, java.util.Map<String, String> errors) {
    }
}
