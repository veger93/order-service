package com.service.orderservice.service;

import com.service.orderservice.dto.AddToCartRequest;
import com.service.orderservice.dto.CartItemResponse;
import com.service.orderservice.dto.CartResponse;
import com.service.orderservice.entity.CartItem;
import com.service.orderservice.repository.CartItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;

    // Получить корзину пользователя
    public CartResponse getCart(String userEmail) {
        List<CartItem> items = cartItemRepository.findByUserEmail(userEmail);
        return buildCartResponse(items);
    }

    // Добавить товар в корзину
    @Transactional
    public CartResponse addToCart(String userEmail, AddToCartRequest request) {

        // Проверяем — может товар уже в корзине
        Optional<CartItem> existing = cartItemRepository.findByUserEmailAndProductId(userEmail, request.getProductId());

        if (existing.isPresent()) {
            // Товар уже есть — просто увеличиваем количество
            CartItem item = existing.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
            cartItemRepository.save(item);
        } else {
            // Нового товара ещё нет — создаём запись
            CartItem item = CartItem.builder()
                    .userEmail(userEmail)
                    .productId(request.getProductId())
                    .productName(request.getProductName())
                    .productPrice(request.getProductPrice())
                    .quantity(request.getQuantity())
                    .unit(request.getUnit())
                    .build();
            cartItemRepository.save(item);
        }

        return getCart(userEmail);
    }

    // Изменить количество товара
    @Transactional
    public CartResponse updateQuantity(String userEmail, Long productId, Integer quantity) {
        CartItem item = cartItemRepository
                .findByUserEmailAndProductId(userEmail, productId)
                .orElseThrow(() -> new RuntimeException("Товар не найден в корзине"));

        if (quantity <= 0) {
            // Если количество 0 или меньше — удаляем из корзины
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(quantity);
            cartItemRepository.save(item);
        }

        return getCart(userEmail);
    }

    // Удалить товар из корзины
    @Transactional
    public CartResponse removeFromCart(String userEmail, Long productId) {
        cartItemRepository.deleteByUserEmailAndProductId(userEmail, productId);
        return getCart(userEmail);
    }

    // Очистить корзину полностью
    @Transactional
    public void clearCart(String userEmail) {
        cartItemRepository.deleteByUserEmail(userEmail);
    }

    // Собираем ответ — считаем итоги
    private CartResponse buildCartResponse(List<CartItem> items) {
        List<CartItemResponse> itemResponses = items.stream()
                .map(item -> CartItemResponse.builder()
                        .id(item.getId())
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .productPrice(item.getProductPrice())
                        .quantity(item.getQuantity())
                        .unit(item.getUnit())
                        // subtotal считаем здесь, не храним в БД
                        .subtotal(item.getProductPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                        .build())
                .collect(Collectors.toList());

        // Суммируем все subtotal через reduce
        BigDecimal total = itemResponses.stream()
                .map(CartItemResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartResponse.builder()
                .items(itemResponses)
                .totalItems(itemResponses.size())
                .totalAmount(total)
                .build();
    }
}
