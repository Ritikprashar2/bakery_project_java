package com.bakery.bakery.service.interfaces;

import com.bakery.bakery.dto.CheckoutRequest;
import com.bakery.bakery.dto.OrderResponse;
import com.bakery.bakery.enums.OrderStatus;

import java.util.List;

public interface OrderService {
    OrderResponse checkout(String email, CheckoutRequest request);

    List<OrderResponse> getMyOrders(String email);

    OrderResponse trackOrder(String email, Long orderId);

    List<OrderResponse> getAllOrders();

    OrderResponse updateOrderStatus(Long orderId, OrderStatus status);
}
