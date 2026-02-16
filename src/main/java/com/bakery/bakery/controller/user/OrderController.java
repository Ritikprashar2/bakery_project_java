package com.bakery.bakery.controller.user;

import com.bakery.bakery.dto.CheckoutRequest;
import com.bakery.bakery.dto.OrderResponse;
import com.bakery.bakery.service.interfaces.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/checkout")
    public OrderResponse checkout(Authentication authentication, @Valid @RequestBody CheckoutRequest request) {
        return orderService.checkout(authentication.getName(), request);
    }

    @GetMapping
    public List<OrderResponse> myOrders(Authentication authentication) {
        return orderService.getMyOrders(authentication.getName());
    }

    @GetMapping("/{orderId}/status")
    public OrderResponse trackOrder(Authentication authentication, @PathVariable Long orderId) {
        return orderService.trackOrder(authentication.getName(), orderId);
    }
}
