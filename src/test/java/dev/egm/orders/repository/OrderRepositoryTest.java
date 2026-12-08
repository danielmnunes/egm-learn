package dev.egm.orders.repository;

import dev.egm.orders.domain.Order;
import dev.egm.orders.domain.OrderStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void persistsAndQueriesOrdersByCustomerAndStatus() {
        var order = new Order("cust-jpa-1", 15000L, "BRL");
        order.confirm();
        var saved = orderRepository.saveAndFlush(order);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(orderRepository.findByCustomerIdOrderByCreatedAtDesc("cust-jpa-1"))
                .hasSize(1)
                .first()
                .extracting(Order::getStatus)
                .isEqualTo(OrderStatus.CONFIRMED);
    }
}
