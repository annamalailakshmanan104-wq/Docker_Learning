package com.example.ecom.order;
import java.math.BigDecimal;
public record ProductInfo(Long id, String name, String description, BigDecimal price, Integer stock) {}
