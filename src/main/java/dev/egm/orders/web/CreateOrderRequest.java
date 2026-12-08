package dev.egm.orders.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateOrderRequest(
        @NotBlank(message = "customerId is required")
        @Size(max = 64, message = "customerId must not exceed 64 characters")
        String customerId,

        @Positive(message = "amountCents must be greater than zero")
        long amountCents,

        @NotBlank(message = "currency is required")
        @Pattern(regexp = "^[A-Za-z]{3}$", message = "currency must be a 3-letter ISO code")
        String currency
) {
}
