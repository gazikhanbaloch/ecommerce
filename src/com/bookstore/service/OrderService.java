package com.bookstore.service;

import com.bookstore.auth.AuthService;
import com.bookstore.exception.BookNotFoundException;
import com.bookstore.model.*;
import com.bookstore.repository.*;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class OrderService {
    private final OrderRepository orderRepository;
    private final BookRepository  bookRepository;
    private final AuthService     authService;

    public OrderService(OrderRepository orderRepository,
                        BookRepository  bookRepository,
                        AuthService     authService) {
        this.orderRepository = orderRepository;
        this.bookRepository  = bookRepository;
        this.authService     = authService;
    }

    private String generateOrderId() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public Order placeOrder(Map<String, Integer> items) {
        authService.requireLogin();
        User customer = authService.getCurrentUser();
        if (items == null || items.isEmpty())
            throw new IllegalArgumentException("Order must contain at least one item.");

        Order order = new Order(generateOrderId(), customer);
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            Book book = bookRepository.findById(entry.getKey());
            int  qty  = entry.getValue();
            if (qty <= 0) throw new IllegalArgumentException("Quantity must be positive.");
            if (!book.isAvailable() || book.getQuantity() < qty)
                throw new IllegalStateException("Insufficient stock for: " + book.getTitle());
            book.reduceStock(qty);
            order.addItem(book, qty);
        }
        order.updateStatus(Order.Status.CONFIRMED);
        orderRepository.save(order);
        System.out.println("Order placed!\n" + order);
        return order;
    }

    public boolean cancelOrder(String orderId) {
        authService.requireLogin();
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BookNotFoundException(orderId));
        User current = authService.getCurrentUser();
        if (!current.isAdmin() &&
                !order.getCustomer().getUserId().equals(current.getUserId()))
            throw new com.bookstore.exception.AuthenticationException(
                    "You can only cancel your own orders.");
        if (order.cancelOrder()) {
            order.getItems().forEach(i -> i.getBook().addStock(i.getQuantity()));
            System.out.println("Order cancelled: " + orderId);
            return true;
        }
        System.out.println("Cannot cancel order in status: " + order.getStatus());
        return false;
    }

    public void updateOrderStatus(String orderId, Order.Status newStatus) {
        authService.requireAdmin();
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BookNotFoundException(orderId));
        order.updateStatus(newStatus);
        System.out.println("Order " + orderId + " status → " + newStatus);
    }

    public List<Order> getMyOrders() {
        authService.requireLogin();
        return orderRepository.findByCustomerId(
                authService.getCurrentUser().getUserId());
    }

    public List<Order> getAllOrders() {
        authService.requireAdmin();
        return orderRepository.findAll();
    }

    public void printSalesReport() {
        authService.requireAdmin();
        List<Order> all = orderRepository.findAll();
        double total = all.stream()
                .filter(o -> o.getStatus() != Order.Status.CANCELLED)
                .mapToDouble(Order::getTotalAmount).sum();
        System.out.println("\n========== SALES REPORT ==========");
        System.out.printf("Total orders    : %d%n", all.size());
        System.out.printf("Revenue (net)   : $%.2f%n", total);
        long cancelled = all.stream()
                .filter(o -> o.getStatus() == Order.Status.CANCELLED).count();
        System.out.printf("Cancelled orders: %d%n", cancelled);
        System.out.println("==================================\n");
    }
}