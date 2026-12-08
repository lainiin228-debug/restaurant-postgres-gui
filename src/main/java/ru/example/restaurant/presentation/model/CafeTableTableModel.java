package ru.example.restaurant.presentation.model;

import ru.example.restaurant.domain.model.CafeTable;

public final class CafeTableTableModel extends ReadOnlyTableModel<CafeTable> {
    public CafeTableTableModel() { super("ID", "Номер стола", "Мест", "Статус"); }

    @Override public Object getValueAt(int row, int column) {
        CafeTable table = rowAt(row);
        return switch (column) {
            case 0 -> table.id();
            case 1 -> table.number();
            case 2 -> table.seats();
            case 3 -> table.status();
            default -> throw new IndexOutOfBoundsException("column=" + column);
        };
    }

    @Override public Class<?> getColumnClass(int column) {
        return switch (column) {
            case 0 -> Long.class;
            case 1, 2 -> Integer.class;
            default -> String.class;
        };
    }
}
