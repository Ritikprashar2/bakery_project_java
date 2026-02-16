package com.bakery.bakery.dto;

import com.bakery.bakery.enums.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CheckoutRequest(
        @NotBlank String deliveryAddress,
        @NotNull PaymentMethod paymentMethod
) {
}
