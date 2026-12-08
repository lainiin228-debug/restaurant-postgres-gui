package ru.example.restaurant.application;

import ru.example.restaurant.domain.model.CafeTable;
import ru.example.restaurant.domain.model.OrderSummary;
import ru.example.restaurant.domain.repository.CafeTableRepository;
import ru.example.restaurant.domain.repository.OrderRepository;
import java.util.List;
import java.util.Objects;

public final class RestaurantOverviewService {
    private final CafeTableRepository tables;
    private final OrderRepository orders;

    public RestaurantOverviewService(CafeTableRepository tables, OrderRepository orders) {
        this.tables = Objects.requireNonNull(tables);
        this.orders = Objects.requireNonNull(orders);
    }

    public List<CafeTable> getTables() { return tables.findAll(); }
    public List<OrderSummary> getOrders() { return orders.findAll(); }
}
