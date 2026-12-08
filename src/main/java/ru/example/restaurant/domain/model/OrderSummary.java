package ru.example.restaurant.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderSummary(long id, Integer tableNumber, LocalDateTime createdAt,
                           String status, BigDecimal total) { }
