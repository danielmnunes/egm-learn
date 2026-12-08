package dev.egm.orders.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderTest {

    @Test
    @DisplayName("New order starts as PENDING and normalizes currency")
    void createsPendingOrderWithNormalizedCurrency() {
        var order = new Order("cust-123", 4990L, "brl");

        assertThat(order.getCustomerId()).isEqualTo("cust-123");
        assertThat(order.getAmountCents()).isEqualTo(4990L);
        assertThat(order.getCurrency()).isEqualTo("BRL");
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
    }

    @Test
    @DisplayName("PENDING order can transition to CONFIRMED")
    void confirmsPendingOrder() {
        var order = new Order("cust-123", 1000L, "USD");

        order.confirm();

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
    }

    @Test
    @DisplayName("CANCELLED order cannot be confirmed")
    void rejectsConfirmingCancelledOrder() {
        var order = new Order("cust-123", 1000L, "USD");
        order.cancel();

        assertThatThrownBy(order::confirm)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Only PENDING orders can be confirmed");
    }
}
