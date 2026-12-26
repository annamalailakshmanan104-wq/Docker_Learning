package com.example.ecom.payment;
import java.math.BigDecimal;
public record OrderInfo(Long id, Long customerId, String customerName, Long productId, String productName,
                        Integer quantity, BigDecimal totalAmount, String status, String createdAt) {}
