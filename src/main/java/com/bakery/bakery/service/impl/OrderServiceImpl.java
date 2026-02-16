package com.bakery.bakery.service.impl;

import com.bakery.bakery.dto.CheckoutRequest;
import com.bakery.bakery.dto.OrderResponse;
import com.bakery.bakery.entity.*;
import com.bakery.bakery.enums.OrderStatus;
import com.bakery.bakery.enums.PaymentStatus;
import com.bakery.bakery.exception.BadRequestException;
import com.bakery.bakery.exception.ResourceNotFoundException;
import com.bakery.bakery.mapper.EntityMapper;
import com.bakery.bakery.repository.*;
import com.bakery.bakery.service.interfaces.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final UserRepository userRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;

    @Override
    @Transactional
    public OrderResponse checkout(String email, CheckoutRequest request) {
        User user = getUserByEmail(email);
        List<CartItem> cartItems = cartItemRepository.findByUser(user);

        if (cartItems.isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        BigDecimal total = cartItems.stream()
                .map(c -> c.getProduct().getPrice().multiply(BigDecimal.valueOf(c.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = Order.builder()
                .user(user)
                .status(OrderStatus.PLACED)
                .totalAmount(total)
                .deliveryAddress(request.deliveryAddress())
                .items(new ArrayList<>())
                .build();

        for (CartItem cartItem : cartItems) {
            OrderItem item = OrderItem.builder()
                    .order(order)
                    .product(cartItem.getProduct())
                    .quantity(cartItem.getQuantity())
                    .unitPrice(cartItem.getProduct().getPrice())
                    .build();
            order.getItems().add(item);
        }

        Order savedOrder = orderRepository.save(order);

        Payment payment = Payment.builder()
                .order(savedOrder)
                .method(request.paymentMethod())
                .status(PaymentStatus.PENDING)
                .amount(total)
                .build();

        Payment savedPayment = paymentRepository.save(payment);
        cartItemRepository.deleteByUser(user);

        return EntityMapper.toOrderResponse(savedOrder, savedPayment);
    }

    @Override
    public List<OrderResponse> getMyOrders(String email) {
        User user = getUserByEmail(email);
        return orderRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .map(order -> EntityMapper.toOrderResponse(order,
                        paymentRepository.findByOrder(order).orElseThrow(() -> new ResourceNotFoundException("Payment not found"))))
                .toList();
    }

    @Override
    public OrderResponse trackOrder(String email, Long orderId) {
        User user = getUserByEmail(email);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        if (!order.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Order not found for user");
        }
        Payment payment = paymentRepository.findByOrder(order)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
        return EntityMapper.toOrderResponse(order, payment);
    }

    @Override
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(order -> EntityMapper.toOrderResponse(order,
                        paymentRepository.findByOrder(order).orElseThrow(() -> new ResourceNotFoundException("Payment not found"))))
                .toList();
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        order.setStatus(status);
        Order saved = orderRepository.save(order);
        Payment payment = paymentRepository.findByOrder(saved)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
        if (status == OrderStatus.DELIVERED) {
            payment.setStatus(PaymentStatus.SUCCESS);
            paymentRepository.save(payment);
        }
        return EntityMapper.toOrderResponse(saved, payment);
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
