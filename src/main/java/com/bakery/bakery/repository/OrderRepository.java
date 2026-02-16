package com.bakery.bakery.repository;

import com.bakery.bakery.entity.Order;
import com.bakery.bakery.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserOrderByCreatedAtDesc(User user);
}
