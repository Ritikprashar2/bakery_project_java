package com.bakery.bakery.dto;

import com.bakery.bakery.enums.OrderStatus;
import com.bakery.bakery.enums.PaymentMethod;
import com.bakery.bakery.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long orderId,
        OrderStatus status,
        BigDecimal total,
        String deliveryAddress,
        PaymentMethod paymentMethod,
        PaymentStatus paymentStatus,
        LocalDateTime createdAt,
        List<OrderItemResponse> items
) {
}
