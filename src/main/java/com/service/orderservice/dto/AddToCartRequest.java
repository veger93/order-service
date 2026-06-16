package com.service.orderservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AddToCartRequest {

    @NotNull(message = "ID товара обязателен")
    private Long productId;

    @NotBlank(message = "Название товара обязательно")
    private String productName;

    @NotNull(message = "Цена обязательна")
    @DecimalMin(value = "0.01", message = "Цена должна быть больше нуля")
    private BigDecimal productPrice;

    @NotNull(message = "Количество обязательно")
    @Min(value = 1, message = "Количество мин 1")
    private Integer quantity;

    @NotBlank(message = "Единица измерения обязательна")
    private String unit;
}
