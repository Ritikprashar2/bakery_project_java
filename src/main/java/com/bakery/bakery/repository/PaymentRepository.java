package com.bakery.bakery.repository;

import com.bakery.bakery.entity.Order;
import com.bakery.bakery.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByOrder(Order order);
}
