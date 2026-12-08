package ru.example.restaurant.presentation.panel;

import ru.example.restaurant.presentation.component.UiTaskRunner;
import ru.example.restaurant.presentation.model.ReadOnlyTableModel;
import ru.example.restaurant.presentation.theme.AppStyle;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.util.List;
import java.util.function.Supplier;

public final class ReadOnlyDataPanel<T> extends JPanel {
    private final ReadOnlyTableModel<T> model;
    private final Supplier<List<T>> loader;
    private final JLabel status = AppStyle.mutedLabel("Загрузка данных…");
    private final JButton refreshButton = AppStyle.secondaryButton("Обновить");

    public ReadOnlyDataPanel(ReadOnlyTableModel<T> model, Supplier<List<T>> loader) {
        this.model = model;
        this.loader = loader;
        setLayout(new BorderLayout(AppStyle.SECTION_GAP, AppStyle.SECTION_GAP));
        setBackground(AppStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));
        JTable table = new JTable(model);
        AppStyle.configureTable(table);
        add(AppStyle.scrollPane(table), BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(status, BorderLayout.WEST);
        footer.add(refreshButton, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
        refreshButton.addActionListener(event -> refresh());
        refresh();
    }

    private void refresh() {
        status.setText("Загружаю данные…");
        AbstractButton[] controls = {refreshButton};
        UiTaskRunner.run(this, controls, loader::get, rows -> {
            model.setRows(rows);
            status.setText("Записей: " + rows.size());
        });
    }
}
