package com.service.orderservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
* Одна позиция в корзине пользователя:
*/

@Entity
@Table(name = "cart_items",
        uniqueConstraints = {
                // Один пользователь не может добавить один товар дважды —
                // вместо этого увеличиваем quantity)
                @UniqueConstraint(columnNames = {"user_email", "product_id"})
        })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {  //

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Email пользователя из JWT токена — не храним userId
    // потому что users живут в auth-service, а мы не делаем межсервисных запросов пока
    @Column(name = "user_email", nullable = false)
    private String userEmail;

    //ID товара из product-service
    @Column(name = "product_id", nullable = false)
    private Long productId;

    // Название и цену сохраняем в момент добавления в корзину —
    // если цена изменится пока товар в корзине, пользователь увидит актуальную
    // цену только после обновления корзины
    @Column(nullable = false)
    private String productName;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal productPrice;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private String unit;
}
