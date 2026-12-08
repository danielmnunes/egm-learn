package dev.egm.orders.service;

import dev.egm.orders.domain.Order;
import dev.egm.orders.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Order createOrder(String customerId, long amountCents, String currency) {
        Order order = new Order(customerId, amountCents, currency);
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Order getOrder(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    @Transactional(readOnly = true)
    public List<Order> listOrders(String customerId) {
        if (customerId != null && !customerId.isBlank()) {
            return orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId.trim());
        }
        return orderRepository.findAll();
    }

    @Transactional
    public Order confirmOrder(UUID orderId) {
        Order order = getOrder(orderId);
        try {
            order.confirm();
        } catch (IllegalStateException ex) {
            throw new InvalidOrderStateException(ex.getMessage());
        }
        return orderRepository.save(order);
    }

    @Transactional
    public Order cancelOrder(UUID orderId) {
        Order order = getOrder(orderId);
        try {
            order.cancel();
        } catch (IllegalStateException ex) {
            throw new InvalidOrderStateException(ex.getMessage());
        }
        return orderRepository.save(order);
    }
}
