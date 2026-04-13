package com.example.demo.entity;
import com.example.demo.entity.Customer;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Customer customer;

    @ManyToOne
    private Product product;

    private LocalDateTime orderDate;
    private String status;

    public Order() {}

    public Order(Customer customer, Product product, String status) {
        this.customer = customer;
        this.product = product;
        this.orderDate = LocalDateTime.now();
        this.status = status;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}