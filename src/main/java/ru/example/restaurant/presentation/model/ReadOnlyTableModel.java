package ru.example.restaurant.presentation.model;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public abstract class ReadOnlyTableModel<T> extends AbstractTableModel {
    private final String[] columns;
    private List<T> rows = List.of();

    protected ReadOnlyTableModel(String... columns) { this.columns = columns.clone(); }

    public final void setRows(List<T> rows) {
        this.rows = List.copyOf(rows);
        fireTableDataChanged();
    }

    public final T rowAt(int modelIndex) { return rows.get(modelIndex); }

    @Override public final int getRowCount() { return rows.size(); }
    @Override public final int getColumnCount() { return columns.length; }
    @Override public final String getColumnName(int column) { return columns[column]; }
    @Override public final boolean isCellEditable(int row, int column) { return false; }
    @Override public abstract Object getValueAt(int row, int column);
}
