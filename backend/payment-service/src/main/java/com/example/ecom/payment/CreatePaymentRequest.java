package com.example.ecom.payment;
public record CreatePaymentRequest(Long orderId, String paymentMethod) {}
