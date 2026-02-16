package com.bakery.bakery.controller.user;

import com.bakery.bakery.dto.CartItemRequest;
import com.bakery.bakery.dto.CartResponse;
import com.bakery.bakery.service.interfaces.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public CartResponse getCart(Authentication authentication) {
        return cartService.getCart(authentication.getName());
    }

    @PostMapping
    public CartResponse addToCart(Authentication authentication, @Valid @RequestBody CartItemRequest request) {
        return cartService.addToCart(authentication.getName(), request);
    }

    @DeleteMapping("/{cartItemId}")
    public CartResponse removeFromCart(Authentication authentication, @PathVariable Long cartItemId) {
        return cartService.removeFromCart(authentication.getName(), cartItemId);
    }

    @DeleteMapping
    public void clearCart(Authentication authentication) {
        cartService.clearCart(authentication.getName());
    }
}
