package com.bakery.bakery.repository;

import com.bakery.bakery.entity.CartItem;
import com.bakery.bakery.entity.Product;
import com.bakery.bakery.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUser(User user);

    Optional<CartItem> findByUserAndProduct(User user, Product product);

    void deleteByUser(User user);
}
