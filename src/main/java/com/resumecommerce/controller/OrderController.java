package com.resumecommerce.controller;

import com.resumecommerce.dto.OrderDtos.OrderResponse;
import com.resumecommerce.service.OrderService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    OrderResponse checkout() {
        return orderService.checkout();
    }

    @GetMapping
    List<OrderResponse> myOrders() {
        return orderService.myOrders();
    }

    @GetMapping("/{orderNumber}")
    OrderResponse getMyOrder(@PathVariable String orderNumber) {
        return orderService.getMyOrder(orderNumber);
    }
}
