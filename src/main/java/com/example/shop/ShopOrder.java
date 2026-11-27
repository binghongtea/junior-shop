package com.example.shop;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public record ShopOrder(String id, Long productId, String productName, BigDecimal unitPrice,
                        Integer quantity, BigDecimal total, String status, LocalDateTime createdAt) {}
