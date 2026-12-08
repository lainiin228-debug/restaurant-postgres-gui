package ru.example.restaurant.domain.repository;

import ru.example.restaurant.domain.model.OrderSummary;
import java.util.List;

public interface OrderRepository {
    List<OrderSummary> findAll();
}
