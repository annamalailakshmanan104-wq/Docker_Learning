package com.example.ecom.order;
public record CreateOrderRequest(Long customerId, Long productId, Integer quantity) {}
