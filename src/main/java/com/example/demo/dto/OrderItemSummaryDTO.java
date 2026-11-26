package com.example.demo.dto;
import java.math.BigDecimal;

public record OrderItemSummaryDTO(
	int productId,
    String productName,
    int quantity,
    BigDecimal pricePerUnit,
    BigDecimal totalPrice,
    String imageUrl
) {}