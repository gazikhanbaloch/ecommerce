package com.bookstore.repository;

import com.bookstore.model.Order;
import java.util.*;
import java.util.stream.Collectors;

public class OrderRepository {
    private final Map<String, Order> orders = new HashMap<>();

    public void save(Order order)        { orders.put(order.getOrderId(), order); }

    public Optional<Order> findById(String orderId) {
        return Optional.ofNullable(orders.get(orderId));
    }

    public List<Order> findAll()         { return new ArrayList<>(orders.values()); }

    public List<Order> findByCustomerId(String userId) {
        return orders.values().stream()
                .filter(o -> o.getCustomer().getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    public List<Order> findByStatus(Order.Status status) {
        return orders.values().stream()
                .filter(o -> o.getStatus() == status)
                .collect(Collectors.toList());
    }

    public int count() { return orders.size(); }
}