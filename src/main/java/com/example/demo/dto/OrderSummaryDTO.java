package com.example.demo.dto;

import java.math.BigDecimal;
import java.util.List;

import com.example.demo.enums.OrderStatus;
import com.example.demo.enums.PaymentStatus;

public record OrderSummaryDTO(
        String orderId,
        BigDecimal totalAmount,
        OrderStatus status,
        PaymentStatus paymentStatus,
        String paymentMethod,
        List<OrderItemSummaryDTO> items
) {
}