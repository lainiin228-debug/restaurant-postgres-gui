package ru.example.restaurant.presentation.model;

import ru.example.restaurant.domain.model.OrderSummary;

public final class OrderTableModel extends ReadOnlyTableModel<OrderSummary> {
    public OrderTableModel() { super("ID заказа", "Создан", "Статус", "Стол", "Сумма"); }

    @Override public Object getValueAt(int row, int column) {
        OrderSummary order = rowAt(row);
        return switch (column) {
            case 0 -> order.id();
            case 1 -> order.createdAt().toString().replace('T', ' ');
            case 2 -> order.status();
            case 3 -> order.tableNumber() == null ? "Без столика" : String.valueOf(order.tableNumber());
            case 4 -> order.total();
            default -> throw new IndexOutOfBoundsException("column=" + column);
        };
    }

    @Override public Class<?> getColumnClass(int column) {
        return switch (column) {
            case 0 -> Long.class;
            case 4 -> java.math.BigDecimal.class;
            default -> String.class;
        };
    }
}
