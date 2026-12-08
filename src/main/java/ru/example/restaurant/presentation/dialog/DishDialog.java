package ru.example.restaurant.presentation.dialog;

import ru.example.restaurant.domain.model.Dish;
import ru.example.restaurant.presentation.theme.AppStyle;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Component;
import java.math.BigDecimal;

public final class DishDialog {
    private DishDialog() { }

    public static Dish show(Component owner, Dish current) {
        JTextField nameField = new JTextField(current == null ? "" : current.name(), 26);
        AppStyle.configureTextField(nameField);
        JComboBox<String> categoryBox = new JComboBox<>(
                new String[]{"Супы", "Салаты", "Горячее", "Десерты", "Напитки"});
        categoryBox.setEditable(true);
        categoryBox.setFont(AppStyle.BASE_FONT);
        if (current != null) categoryBox.setSelectedItem(current.category());
        JTextField priceField = new JTextField(current == null ? "" : current.price().toPlainString(), 26);
        AppStyle.configureTextField(priceField);
        JCheckBox available = new JCheckBox("Блюдо доступно", current == null || current.available());
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(AppStyle.SURFACE);
        form.setBorder(BorderFactory.createEmptyBorder(AppStyle.FORM_VERTICAL_PADDING,
                AppStyle.FORM_HORIZONTAL_PADDING, AppStyle.FORM_VERTICAL_PADDING,
                AppStyle.FORM_HORIZONTAL_PADDING));
        addRow(form, 0, "Название", nameField);
        addRow(form, 1, "Категория", categoryBox);
        addRow(form, 2, "Цена", priceField);
        GridBagConstraints check = new GridBagConstraints();
        check.gridx = 1; check.gridy = 3; check.anchor = GridBagConstraints.WEST;
        check.insets = new Insets(AppStyle.FORM_ROW_GAP, AppStyle.FIELD_GAP,
                AppStyle.FORM_ROW_GAP, AppStyle.FIELD_GAP);
        form.add(available, check);

        while (true) {
            int choice = JOptionPane.showConfirmDialog(owner, form,
                    current == null ? "Новое блюдо" : "Редактирование блюда",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) return null;
            try {
                String name = nameField.getText().trim();
                String category = String.valueOf(categoryBox.getEditor().getItem()).trim();
                BigDecimal price = new BigDecimal(priceField.getText().trim().replace(',', '.'));
                if (name.isEmpty()) throw new IllegalArgumentException("Введите название блюда.");
                if (category.isEmpty()) throw new IllegalArgumentException("Укажите категорию блюда.");
                if (price.signum() <= 0) throw new IllegalArgumentException("Цена должна быть больше нуля.");
                return new Dish(current == null ? 0 : current.id(), name, category, price, available.isSelected());
            } catch (NumberFormatException e) {
                showValidationError(owner, "Введите корректную цену, например 850.00.");
            } catch (IllegalArgumentException e) {
                showValidationError(owner, e.getMessage());
            }
        }
    }

    private static void addRow(JPanel panel, int row, String label, Component field) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0; labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets = new Insets(AppStyle.FORM_ROW_GAP, AppStyle.FIELD_GAP,
                AppStyle.FORM_ROW_GAP, AppStyle.FIELD_GAP);
        panel.add(new JLabel(label), labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1; fieldConstraints.gridy = row;
        fieldConstraints.weightx = 1; fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(AppStyle.FORM_ROW_GAP, AppStyle.FIELD_GAP,
                AppStyle.FORM_ROW_GAP, AppStyle.FIELD_GAP);
        panel.add(field, fieldConstraints);
    }

    private static void showValidationError(Component owner, String message) {
        JOptionPane.showMessageDialog(owner, message, "Проверьте данные", JOptionPane.WARNING_MESSAGE);
    }
}
