package ru.example.restaurant.domain.model;

import java.math.BigDecimal;

public record Dish(long id, String name, String category, BigDecimal price, boolean available) { }
