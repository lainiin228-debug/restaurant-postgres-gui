package ru.example.restaurant.presentation.model;

import ru.example.restaurant.domain.model.Dish;

public final class DishTableModel extends ReadOnlyTableModel<Dish> {
    public DishTableModel() { super("ID", "Название", "Категория", "Цена", "Доступность"); }

    @Override public Object getValueAt(int row, int column) {
        Dish dish = rowAt(row);
        return switch (column) {
            case 0 -> dish.id();
            case 1 -> dish.name();
            case 2 -> dish.category();
            case 3 -> dish.price();
            case 4 -> dish.available() ? "Доступно" : "Временно нет";
            default -> throw new IndexOutOfBoundsException("column=" + column);
        };
    }

    @Override public Class<?> getColumnClass(int column) {
        return switch (column) {
            case 0 -> Long.class;
            case 3 -> java.math.BigDecimal.class;
            default -> String.class;
        };
    }
}
