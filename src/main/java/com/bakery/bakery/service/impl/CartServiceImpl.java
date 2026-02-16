package com.bakery.bakery.service.impl;

import com.bakery.bakery.dto.CartItemRequest;
import com.bakery.bakery.dto.CartResponse;
import com.bakery.bakery.entity.CartItem;
import com.bakery.bakery.entity.Product;
import com.bakery.bakery.entity.User;
import com.bakery.bakery.exception.ResourceNotFoundException;
import com.bakery.bakery.mapper.EntityMapper;
import com.bakery.bakery.repository.CartItemRepository;
import com.bakery.bakery.repository.ProductRepository;
import com.bakery.bakery.repository.UserRepository;
import com.bakery.bakery.service.interfaces.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    @Override
    public CartResponse getCart(String email) {
        User user = getUserByEmail(email);
        var items = cartItemRepository.findByUser(user);
        var mapped = items.stream().map(EntityMapper::toCartItemResponse).toList();
        BigDecimal total = mapped.stream().map(i -> i.lineTotal()).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(mapped, total);
    }

    @Override
    public CartResponse addToCart(String email, CartItemRequest request) {
        User user = getUserByEmail(email);
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        CartItem cartItem = cartItemRepository.findByUserAndProduct(user, product)
                .orElse(CartItem.builder().user(user).product(product).quantity(0).build());
        cartItem.setQuantity(cartItem.getQuantity() + request.quantity());
        cartItemRepository.save(cartItem);
        return getCart(email);
    }

    @Override
    public CartResponse removeFromCart(String email, Long cartItemId) {
        User user = getUserByEmail(email);
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        if (!item.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Cart item not found for user");
        }
        cartItemRepository.delete(item);
        return getCart(email);
    }

    @Override
    public void clearCart(String email) {
        cartItemRepository.deleteByUser(getUserByEmail(email));
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
