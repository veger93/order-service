package com.service.orderservice.service;

import com.service.orderservice.dto.OrderItemResponse;
import com.service.orderservice.dto.OrderResponse;
import com.service.orderservice.entity.CartItem;
import com.service.orderservice.entity.Order;
import com.service.orderservice.entity.OrderItem;
import com.service.orderservice.repository.CartItemRepository;
import com.service.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final CartService cartService;

    // Оформить заказ из корзины
    @Transactional
    public OrderResponse checkout(String userEmail, String deliveryAddress) {

        List<CartItem> cartItems = cartItemRepository.findByUserEmail(userEmail);

        if (cartItems.isEmpty()) {
            throw new RuntimeException("Карзина пуста - нечего оформлять");
        }

        //Считаем итоговую сумму
        BigDecimal total = cartItems.stream()
                .map(item -> item.getProductPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        //Создаем заказ
        Order order = Order.builder()
                .userEmail(userEmail)
                .status(Order.OrderStatus.PENDING)
                .totalAmount(total)
                .deliveryAddress(deliveryAddress)
                .build();

        // Конвертируем позиции корзины в позиции заказа
        // Это важно — фиксируем цены на текущий момент
        List<OrderItem> orderItems = cartItems.stream()
                .map(cartItem -> OrderItem.builder()
                        .order(order)
                        .productId(cartItem.getProductId())
                        .productName(cartItem.getProductName())
                        .price(cartItem.getProductPrice())
                        .quantity(cartItem.getQuantity())
                        .unit(cartItem.getUnit())
                        .subtotal(cartItem.getProductPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())))
                        .build())
                .collect(Collectors.toList());

        order.setItems(orderItems);
        Order saveOrder = orderRepository.save(order);

        //Очищаем корзину после успешного оформления
        cartService.clearCart(userEmail);

        return toResponse(saveOrder);
    }

    // История заказов пользователя
    public List<OrderResponse> getUserOrders(String userEmail) {
        return orderRepository.findByUserEmailOrderByCreatedAtDesc(userEmail)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // Получить конкретный заказ
    public OrderResponse getOrderById(String userEmail, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Заказ не найден с Id: " + orderId));

        //Проверяем что заказ принадлежит этому пользователю
        if (!order.getUserEmail().equals(userEmail)) {
            throw new RuntimeException("Доступ запрещен");
        }

        return toResponse(order);
    }

    // Отменить заказ
    @Transactional
    public OrderResponse cancelOrder(String userEmail, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Заказ не найден с id: " + orderId));

        //Проверяем что заказ принадлежит этому пользователю
        if (!order.getUserEmail().equals(userEmail)) {
            throw new RuntimeException("Доступ запрещен");
        }

        // Отменить можно только PENDING заказ
        if (order.getStatus() != Order.OrderStatus.PENDING) {
            throw new RuntimeException("Нельзя отменить заказ со статусом: " + order.getStatus());
        }

        order.setStatus(Order.OrderStatus.CANCELLED);
        return toResponse(orderRepository.save(order));
    }

    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(item -> OrderItemResponse.builder()
                        .id(item.getId())
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .price(item.getPrice())
                        .quantity(item.getQuantity())
                        .unit(item.getUnit())
                        .subtotal(item.getSubtotal())
                        .build())
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .userEmail(order.getUserEmail())
                .status(order.getStatus().name())
                .totalAmount(order.getTotalAmount())
                .deliveryAddress(order.getDeliveryAddress())
                .createdAt(order.getCreatedAt())
                .items(itemResponses)
                .build();
    }
}
