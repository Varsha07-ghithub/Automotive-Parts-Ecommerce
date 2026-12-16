package com.autoparts.service;

import com.autoparts.dto.Dtos.OrderItemResponse;
import com.autoparts.dto.Dtos.OrderRequest;
import com.autoparts.dto.Dtos.OrderResponse;
import com.autoparts.entity.*;
import com.autoparts.exception.BadRequestException;
import com.autoparts.exception.ResourceNotFoundException;
import com.autoparts.repository.CartRepository;
import com.autoparts.repository.OrderRepository;
import com.autoparts.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Placing orders, order history, cancelling, and admin status updates. */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final PaymentGateway paymentGateway;

    public OrderService(OrderRepository orderRepository, CartRepository cartRepository,
                        ProductRepository productRepository, PaymentGateway paymentGateway) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.paymentGateway = paymentGateway;
    }

    /**
     * Turns the user's cart into an order. Everything happens in ONE transaction:
     * if anything fails (e.g. not enough stock), nothing is saved.
     */
    @Transactional
    public OrderResponse placeOrder(User user, OrderRequest request) {
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new BadRequestException("Your cart is empty."));
        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Your cart is empty.");
        }

        String method = request.paymentMethod().trim().toUpperCase();
        if (!method.equals("COD") && !method.equals("ONLINE_TEST")) {
            throw new BadRequestException("Payment method must be COD or ONLINE_TEST.");
        }

        Order order = new Order();
        order.setUser(user);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PLACED);
        order.setShippingAddress(request.shippingAddress().trim());
        order.setPaymentMethod(method);
        order.setPaymentStatus("PENDING");

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem cartItem : cart.getItems()) {
            Product product = productRepository.findById(cartItem.getProduct().getId())
                    .orElseThrow(() -> new BadRequestException("A product in your cart is no longer available."));
            if (cartItem.getQuantity() > product.getStockQuantity()) {
                throw new BadRequestException("Only " + product.getStockQuantity()
                        + " unit(s) of \"" + product.getName() + "\" are in stock.");
            }
            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setProductName(product.getName());
            orderItem.setUnitPrice(product.getPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            order.getItems().add(orderItem);

            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        }
        order.setTotalAmount(total);
        order = orderRepository.save(order);

        if (method.equals("ONLINE_TEST")) {
            PaymentGateway.PaymentResult result = paymentGateway.charge(total, "ORDER-" + order.getId());
            if (!result.success()) {
                throw new BadRequestException("Payment failed: " + result.message());
            }
            order.setPaymentStatus("PAID");
            order.setTransactionId(result.transactionId());
        }

        cart.getItems().clear();
        cartRepository.save(cart);
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersForUser(User user) {
        return orderRepository.findByUserOrderByOrderDateDesc(user).stream().map(this::toResponse).toList();
    }

    /** A customer may cancel their own order until it has been shipped. */
    @Transactional
    public OrderResponse cancelOwnOrder(User user, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .filter(o -> o.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("Order not found."));
        if (order.getStatus() != OrderStatus.PLACED && order.getStatus() != OrderStatus.CONFIRMED) {
            throw new BadRequestException("This order can no longer be cancelled.");
        }
        cancel(order);
        return toResponse(order);
    }

    // ---------------- Admin ----------------

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAllByOrderByOrderDateDesc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public OrderResponse updateStatus(Long orderId, String statusText) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found."));
        OrderStatus newStatus;
        try {
            newStatus = OrderStatus.valueOf(statusText.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Status must be one of: PLACED, CONFIRMED, SHIPPED, DELIVERED, CANCELLED.");
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException("A cancelled order cannot be changed.");
        }
        if (newStatus == OrderStatus.CANCELLED) {
            cancel(order);
        } else {
            order.setStatus(newStatus);
            if (newStatus == OrderStatus.DELIVERED && "COD".equals(order.getPaymentMethod())) {
                order.setPaymentStatus("PAID"); // cash collected on delivery
            }
        }
        return toResponse(order);
    }

    // ---------------- Helpers ----------------

    /** Cancels the order and puts the items back into stock. */
    private void cancel(Order order) {
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
        }
        order.setStatus(OrderStatus.CANCELLED);
        if ("PAID".equals(order.getPaymentStatus())) {
            order.setPaymentStatus("REFUNDED");
        }
    }

    private OrderResponse toResponse(Order o) {
        List<OrderItemResponse> items = o.getItems().stream()
                .map(i -> new OrderItemResponse(i.getProduct().getId(), i.getProductName(), i.getUnitPrice(),
                        i.getQuantity(), i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity()))))
                .toList();
        return new OrderResponse(o.getId(), o.getOrderDate(), o.getStatus().name(), o.getTotalAmount(),
                o.getShippingAddress(), o.getPaymentMethod(), o.getPaymentStatus(), o.getTransactionId(),
                o.getUser().getFullName(), o.getUser().getEmail(), items);
    }
}
