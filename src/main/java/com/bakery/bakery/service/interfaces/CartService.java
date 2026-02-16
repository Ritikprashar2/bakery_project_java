package com.bakery.bakery.service.interfaces;

import com.bakery.bakery.dto.CartItemRequest;
import com.bakery.bakery.dto.CartResponse;

public interface CartService {
    CartResponse getCart(String email);

    CartResponse addToCart(String email, CartItemRequest request);

    CartResponse removeFromCart(String email, Long cartItemId);

    void clearCart(String email);
}
