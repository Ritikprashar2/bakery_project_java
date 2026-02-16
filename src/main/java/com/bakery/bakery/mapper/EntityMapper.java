package com.bakery.bakery.mapper;

import com.bakery.bakery.dto.*;
import com.bakery.bakery.entity.*;

import java.math.BigDecimal;
import java.util.List;

public final class EntityMapper {

    private EntityMapper() {
    }

    public static UserResponse toUserResponse(User user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(), user.getPhone(), user.getAddress(), user.getRole());
    }

    public static ProductResponse toProductResponse(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getDescription(), product.getPrice(),
                product.getQuantity(), product.getCategory(), product.getImageUrl(), product.isAvailable());
    }

    public static CartItemResponse toCartItemResponse(CartItem item) {
        BigDecimal lineTotal = item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        return new CartItemResponse(item.getId(), item.getProduct().getId(), item.getProduct().getName(),
                item.getProduct().getPrice(), item.getQuantity(), lineTotal);
    }

    public static OrderResponse toOrderResponse(Order order, Payment payment) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(i -> new OrderItemResponse(i.getProduct().getId(), i.getProduct().getName(), i.getQuantity(), i.getUnitPrice()))
                .toList();
        return new OrderResponse(order.getId(), order.getStatus(), order.getTotalAmount(), order.getDeliveryAddress(),
                payment.getMethod(), payment.getStatus(), order.getCreatedAt(), items);
    }
}
