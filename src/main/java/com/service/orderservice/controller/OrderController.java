package com.service.orderservice.controller;

import com.service.orderservice.dto.OrderResponse;
import com.service.orderservice.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    private String getUserEmail(HttpServletRequest request) {
        String email = request.getHeader("X-User-Email");
        if (email == null) {
            throw new RuntimeException("Пользователь не авторизован");
        }
        return email;
    }

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(HttpServletRequest request, @RequestParam String deliveryAddress) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(orderService.checkout(getUserEmail(request), deliveryAddress));
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getUserOrders(HttpServletRequest request) {
        return ResponseEntity.ok(orderService.getUserOrders(getUserEmail(request)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(
            HttpServletRequest request,
            @PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(getUserEmail(request), id));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(
            HttpServletRequest request,
            @PathVariable Long id) {
        return ResponseEntity.ok(orderService.cancelOrder(getUserEmail(request), id));
    }
}
