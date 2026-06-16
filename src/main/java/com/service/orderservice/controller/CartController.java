package com.service.orderservice.controller;

import com.service.orderservice.dto.AddToCartRequest;
import com.service.orderservice.dto.CartResponse;
import com.service.orderservice.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    // Читаем email из заголовка который добавил наш JwtInterceptor в gateway
    private String getUserEmail(HttpServletRequest request) {
        String email = request.getHeader("X-User-Email");
        if (email == null) {
            throw new RuntimeException("Пользователь не авторизован");
        }
        return email;
    }

    @GetMapping
    public ResponseEntity<CartResponse> getCart(HttpServletRequest request) {
        return ResponseEntity.ok(cartService.getCart(getUserEmail(request)));
    }

    @PostMapping
    public ResponseEntity<CartResponse> addToCart(HttpServletRequest request, @Valid @RequestBody AddToCartRequest body) {
        return ResponseEntity.ok(cartService.addToCart(getUserEmail(request), body));
    }

    @PutMapping("/{productId}")
    public ResponseEntity<CartResponse> updateQuantity(HttpServletRequest request, @PathVariable Long productId, @RequestParam Integer quantity) {
        return ResponseEntity.ok(cartService.updateQuantity(getUserEmail(request), productId, quantity));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<CartResponse> removeFromCart(HttpServletRequest request, @PathVariable Long productId) {
        return ResponseEntity.ok(cartService.removeFromCart(getUserEmail(request), productId));
    }

    @DeleteMapping
    public ResponseEntity<Void> clearCart(HttpServletRequest request) {
        cartService.clearCart(getUserEmail(request));
        return ResponseEntity.noContent().build();
    }
}
