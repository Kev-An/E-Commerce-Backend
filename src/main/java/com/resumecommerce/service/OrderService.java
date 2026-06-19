package com.resumecommerce.service;

import com.resumecommerce.domain.Cart;
import com.resumecommerce.domain.Order;
import com.resumecommerce.domain.OrderItem;
import com.resumecommerce.domain.Product;
import com.resumecommerce.domain.User;
import com.resumecommerce.dto.OrderDtos.OrderItemResponse;
import com.resumecommerce.dto.OrderDtos.OrderResponse;
import com.resumecommerce.exception.ConflictException;
import com.resumecommerce.exception.NotFoundException;
import com.resumecommerce.repository.CartRepository;
import com.resumecommerce.repository.OrderRepository;
import com.resumecommerce.repository.ProductRepository;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CurrentUserService currentUserService;

    public OrderService(
            CartRepository cartRepository,
            OrderRepository orderRepository,
            ProductRepository productRepository,
            CurrentUserService currentUserService
    ) {
        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public OrderResponse checkout() {
        User user = currentUserService.currentUser();
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new ConflictException("Cannot checkout an empty cart."));
        if (cart.getItems().isEmpty()) {
            throw new ConflictException("Cannot checkout an empty cart.");
        }

        Order order = new Order(nextOrderNumber(), user, cart.total());
        cart.getItems().forEach(item -> {
            Product lockedProduct = productRepository.findByIdForUpdate(item.getProduct().getId())
                    .orElseThrow(() -> new NotFoundException("Product not found."));
            lockedProduct.reserve(item.getQuantity());
            order.addItem(new OrderItem(order, lockedProduct, item.getQuantity()));
        });

        Order savedOrder = orderRepository.save(order);
        cart.clear();
        cartRepository.save(cart);
        return toResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> myOrders() {
        return orderRepository.findByUserOrderByCreatedAtDesc(currentUserService.currentUser()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getMyOrder(String orderNumber) {
        User user = currentUserService.currentUser();
        return orderRepository.findByOrderNumberAndUser(orderNumber, user)
                .map(this::toResponse)
                .orElseThrow(() -> new NotFoundException("Order not found."));
    }

    private String nextOrderNumber() {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        return "ORD-" + date + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private OrderResponse toResponse(Order order) {
        return new OrderResponse(
                order.getOrderNumber(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getCreatedAt(),
                order.getItems().stream().map(this::toItemResponse).toList()
        );
    }

    private OrderItemResponse toItemResponse(OrderItem item) {
        return new OrderItemResponse(
                item.getProductName(),
                item.getUnitPrice(),
                item.getQuantity(),
                item.getLineTotal()
        );
    }
}
