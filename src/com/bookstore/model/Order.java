package com.bookstore.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Order {
    public enum Status { PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED }

    public static class OrderItem {
        private Book   book;
        private int    quantity;
        private double priceAtPurchase;

        public OrderItem(Book book, int quantity) {
            this.book            = book;
            this.quantity        = quantity;
            this.priceAtPurchase = book.getPrice();
        }

        public Book   getBook()            { return book; }
        public int    getQuantity()        { return quantity; }
        public double getPriceAtPurchase() { return priceAtPurchase; }
        public double getSubtotal()        { return priceAtPurchase * quantity; }

        @Override
        public String toString() {
            return String.format("  - '%s' x%d  @  $%.2f  =  $%.2f",
                    book.getTitle(), quantity, priceAtPurchase, getSubtotal());
        }
    }

    private String          orderId;
    private User            customer;
    private List<OrderItem> items;
    private Status          status;
    private LocalDateTime   orderDate;
    private double          totalAmount;

    public Order(String orderId, User customer) {
        this.orderId     = orderId;
        this.customer    = customer;
        this.items       = new ArrayList<>();
        this.status      = Status.PENDING;
        this.orderDate   = LocalDateTime.now();
        this.totalAmount = 0;
    }

    public void addItem(Book book, int quantity) {
        items.add(new OrderItem(book, quantity));
        totalAmount += book.getPrice() * quantity;
    }

    public boolean cancelOrder() {
        if (status == Status.PENDING || status == Status.CONFIRMED) {
            status = Status.CANCELLED;
            return true;
        }
        return false;
    }

    public void updateStatus(Status newStatus) { this.status = newStatus; }

    public String          getOrderId()     { return orderId; }
    public User            getCustomer()    { return customer; }
    public List<OrderItem> getItems()       { return items; }
    public Status          getStatus()      { return status; }
    public LocalDateTime   getOrderDate()   { return orderDate; }
    public double          getTotalAmount() { return totalAmount; }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Order #%s | Customer: %s | Date: %s | Status: %s%n",
                orderId, customer.getName(), orderDate.format(fmt), status));
        items.forEach(i -> sb.append(i).append("\n"));
        sb.append(String.format("  Total: $%.2f", totalAmount));
        return sb.toString();
    }
}