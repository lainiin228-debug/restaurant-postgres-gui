package ru.example.restaurant.presentation.panel;

import ru.example.restaurant.application.MenuService;
import ru.example.restaurant.domain.model.Dish;
import ru.example.restaurant.presentation.component.UiTaskRunner;
import ru.example.restaurant.presentation.dialog.DishDialog;
import ru.example.restaurant.presentation.model.DishTableModel;
import ru.example.restaurant.presentation.theme.AppStyle;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class MenuPanel extends JPanel {
    private final MenuService menu;
    private final DishTableModel model = new DishTableModel();
    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField(22);
    private final JLabel status = AppStyle.mutedLabel("Загрузка меню…");
    private final JButton addButton = AppStyle.primaryButton("Добавить блюдо");
    private final JButton editButton = AppStyle.secondaryButton("Изменить");
    private final JButton deleteButton = AppStyle.dangerButton("Удалить");
    private final JButton refreshButton = AppStyle.secondaryButton("Обновить");
    private final JButton searchButton = AppStyle.secondaryButton("Найти");
    private final AbstractButton[] actions = {addButton, editButton, deleteButton, refreshButton, searchButton};

    public MenuPanel(MenuService menu) {
        this.menu = menu;
        setLayout(new BorderLayout(AppStyle.SECTION_GAP, AppStyle.SECTION_GAP));
        setBackground(AppStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(AppStyle.CONTENT_TOP_PADDING,
                AppStyle.CONTENT_HORIZONTAL_PADDING, AppStyle.CONTENT_BOTTOM_PADDING,
                AppStyle.CONTENT_HORIZONTAL_PADDING));
        buildToolbar();
        AppStyle.configureTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setPreferredWidth(58);
        table.getColumnModel().getColumn(1).setPreferredWidth(270);
        table.getColumnModel().getColumn(2).setPreferredWidth(180);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(4).setPreferredWidth(140);
        add(AppStyle.scrollPane(table), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) updateSelectionState();
        });
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && table.getSelectedRow() >= 0) editDish();
            }
        });
        refresh();
    }

    private void buildToolbar() {
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        JPanel search = new JPanel(new BorderLayout(AppStyle.CONTROL_GAP, 0));
        search.setOpaque(false);
        AppStyle.configureTextField(searchField);
        searchField.setToolTipText("Поиск по названию или категории");
        search.add(AppStyle.mutedLabel("Поиск"), BorderLayout.WEST);
        search.add(searchField, BorderLayout.CENTER);
        search.add(searchButton, BorderLayout.EAST);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, AppStyle.CONTROL_GAP, 0));
        buttons.setOpaque(false);
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(refreshButton);
        toolbar.add(search, BorderLayout.CENTER);
        toolbar.add(buttons, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        addButton.addActionListener(event -> addDish());
        editButton.addActionListener(event -> editDish());
        deleteButton.addActionListener(event -> deleteDish());
        refreshButton.addActionListener(event -> refresh());
        searchButton.addActionListener(event -> refresh());
        searchField.addActionListener(event -> refresh());
    }

    private void refresh() {
        status.setText("Загружаю меню…");
        UiTaskRunner.run(this, actions, () -> menu.findDishes(searchField.getText()), rows -> {
            model.setRows(rows);
            status.setText(rows.size() + (rows.size() == 1 ? " блюдо" : " блюд"));
            updateSelectionState();
        });
    }

    private void addDish() {
        Dish draft = DishDialog.show(this, null);
        if (draft == null) return;
        UiTaskRunner.runAction(this, actions,
                () -> menu.addDish(draft.name(), draft.category(), draft.price(), draft.available()),
                () -> { status.setText("Блюдо добавлено."); refresh(); });
    }

    private void editDish() {
        Dish selected = selectedDish();
        if (selected == null) return;
        Dish edited = DishDialog.show(this, selected);
        if (edited == null) return;
        UiTaskRunner.runAction(this, actions,
                () -> menu.updateDish(selected.id(), edited.name(), edited.category(), edited.price(), edited.available()),
                () -> { status.setText("Изменения сохранены."); refresh(); });
    }

    private void deleteDish() {
        Dish selected = selectedDish();
        if (selected == null) return;
        int answer = JOptionPane.showConfirmDialog(this,
                "Удалить блюдо «" + selected.name() + "»?\nБлюда, добавленные в заказ, удалить нельзя.",
                "Подтверждение удаления", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        UiTaskRunner.runAction(this, actions,
                () -> menu.deleteDish(selected.id()),
                () -> { status.setText("Блюдо удалено."); refresh(); });
    }

    private Dish selectedDish() {
        int viewIndex = table.getSelectedRow();
        if (viewIndex < 0) return null;
        return model.rowAt(table.convertRowIndexToModel(viewIndex));
    }

    private void updateSelectionState() {
        boolean selected = table.getSelectedRow() >= 0;
        editButton.setEnabled(selected);
        deleteButton.setEnabled(selected);
    }
}
