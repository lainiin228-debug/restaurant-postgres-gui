package ru.example.restaurant.presentation.theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.JTableHeader;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Единая система оформления GUI: цвета, шрифты, отступы и стили компонентов. */
public final class AppStyle {
    public static final Color BACKGROUND = new Color(244, 247, 251);
    public static final Color SURFACE = Color.WHITE;
    public static final Color TEXT = new Color(33, 45, 61);
    public static final Color MUTED = new Color(105, 119, 136);
    public static final Color PRIMARY = new Color(44, 105, 178);
    public static final Color PRIMARY_HOVER = new Color(35, 86, 148);
    public static final Color PRIMARY_TINT = new Color(231, 241, 252);
    public static final Color BORDER = new Color(222, 229, 237);
    public static final Color ROW_ALT = new Color(248, 250, 253);
    public static final Color DANGER = new Color(180, 55, 55);

    public static final int PAGE_PADDING = 22;
    public static final int HEADER_HORIZONTAL_PADDING = 24;
    public static final int HEADER_TOP_PADDING = 22;
    public static final int HEADER_BOTTOM_PADDING = 16;
    public static final int CONTENT_HORIZONTAL_PADDING = 18;
    public static final int CONTENT_TOP_PADDING = 16;
    public static final int CONTENT_BOTTOM_PADDING = 14;
    public static final int TABS_BOTTOM_PADDING = 16;
    public static final int SECTION_GAP = 16;
    public static final int CONTROL_GAP = 8;
    public static final int FIELD_GAP = 10;
    public static final int FORM_VERTICAL_PADDING = 8;
    public static final int FORM_HORIZONTAL_PADDING = 10;
    public static final int FORM_ROW_GAP = 7;
    public static final int TABLE_ROW_HEIGHT = 42;
    public static final int WINDOW_WIDTH = 1080;
    public static final int WINDOW_HEIGHT = 700;
    public static final int WINDOW_MIN_WIDTH = 850;
    public static final int WINDOW_MIN_HEIGHT = 560;
    public static final Font BASE_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font BUTTON_FONT = BASE_FONT.deriveFont(Font.BOLD);
    public static final Font TITLE_FONT = BASE_FONT.deriveFont(Font.BOLD, 24f);
    public static final Font SECTION_FONT = BASE_FONT.deriveFont(Font.BOLD, 16f);

    private AppStyle() { }

    public static void install() {
        UIManager.put("Label.font", BASE_FONT);
        UIManager.put("Button.font", BUTTON_FONT);
        UIManager.put("TextField.font", BASE_FONT);
        UIManager.put("ComboBox.font", BASE_FONT);
        UIManager.put("Table.font", BASE_FONT);
        UIManager.put("TableHeader.font", BUTTON_FONT);
        UIManager.put("TabbedPane.font", BUTTON_FONT);
        UIManager.put("OptionPane.messageFont", BASE_FONT);
        UIManager.put("OptionPane.buttonFont", BUTTON_FONT);
    }

    public static JPanel pagePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, SECTION_GAP));
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(PAGE_PADDING, PAGE_PADDING, PAGE_PADDING, PAGE_PADDING));
        return panel;
    }

    public static JPanel surfacePanel(java.awt.LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(14, 16, 14, 16)));
        return panel;
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE_FONT);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SECTION_FONT);
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel mutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        return label;
    }

    public static JButton primaryButton(String text) { return button(text, PRIMARY, Color.WHITE); }
    public static JButton secondaryButton(String text) { return button(text, SURFACE, TEXT); }
    public static JButton dangerButton(String text) { return button(text, DANGER, Color.WHITE); }

    private static JButton button(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setFont(BUTTON_FONT);
        button.setForeground(foreground);
        button.setBackground(background);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setBorderPainted(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(background.equals(SURFACE) ? BORDER : background, 1, true),
                new EmptyBorder(8, 14, 8, 14)));
        button.setRolloverEnabled(true);
        Color hover = background.equals(PRIMARY) ? PRIMARY_HOVER
                : background.equals(DANGER) ? new Color(146, 39, 39) : ROW_ALT;
        button.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent event) {
                if (button.isEnabled()) button.setBackground(hover);
            }
            @Override public void mouseExited(MouseEvent event) { button.setBackground(background); }
        });
        return button;
    }

    public static JScrollPane scrollPane(JTable table) {
        JScrollPane pane = new JScrollPane(table);
        pane.setBorder(new LineBorder(BORDER, 1, true));
        pane.getViewport().setBackground(SURFACE);
        return pane;
    }

    public static void configureTextField(JTextField field) {
        field.setFont(BASE_FONT);
        field.setForeground(TEXT);
        field.setBackground(SURFACE);
        field.setCaretColor(PRIMARY);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true), new EmptyBorder(7, 10, 7, 10)));
    }

    public static void configureTable(JTable table) {
        table.setFillsViewportHeight(true);
        table.setRowHeight(TABLE_ROW_HEIGHT);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER);
        table.setBackground(SURFACE);
        table.setSelectionBackground(PRIMARY_TINT);
        table.setSelectionForeground(TEXT);
        table.setIntercellSpacing(new java.awt.Dimension(8, 1));
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.setBorder(BorderFactory.createEmptyBorder());
        table.setFont(BASE_FONT);
        JTableHeader header = table.getTableHeader();
        header.setFont(BUTTON_FONT);
        header.setBackground(BACKGROUND);
        header.setForeground(MUTED);
        header.setPreferredSize(new java.awt.Dimension(header.getPreferredSize().width, 40));
        header.setDefaultRenderer(new PaddedHeaderRenderer());

        DefaultTableCellRenderer padded = new PaddedCellRenderer();
        table.setDefaultRenderer(Object.class, padded);
        table.setDefaultRenderer(String.class, padded);
        table.setDefaultRenderer(Long.class, padded);
        table.setDefaultRenderer(Integer.class, padded);
        table.setDefaultRenderer(java.math.BigDecimal.class, padded);
    }

    private static final class PaddedHeaderRenderer extends DefaultTableCellRenderer {
        private PaddedHeaderRenderer() {
            setHorizontalAlignment(SwingConstants.LEFT);
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setFont(BUTTON_FONT);
            setBackground(BACKGROUND);
            setForeground(MUTED);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                    new EmptyBorder(0, 18, 0, 18)));
            return this;
        }
    }

    private static final class PaddedCellRenderer extends DefaultTableCellRenderer {
        private PaddedCellRenderer() { setOpaque(true); }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            setBorder(new EmptyBorder(0, 18, 0, 18));
            if (selected) {
                setBackground(PRIMARY_TINT);
                setForeground(TEXT);
            } else {
                setBackground(row % 2 == 0 ? SURFACE : ROW_ALT);
                setForeground(TEXT);
            }

            int modelColumn = table.convertColumnIndexToModel(column);
            if (modelColumn == 0) {
                setHorizontalAlignment(SwingConstants.CENTER);
            } else if (value instanceof Number) {
                setHorizontalAlignment(SwingConstants.RIGHT);
            } else {
                setHorizontalAlignment(SwingConstants.LEFT);
            }

            if (!selected && value != null) {
                String text = value.toString();
                if ("Доступно".equalsIgnoreCase(text) || "Свободен".equalsIgnoreCase(text)) {
                    setForeground(new Color(35, 125, 85));
                } else if ("Временно нет".equalsIgnoreCase(text) || "Занят".equalsIgnoreCase(text)) {
                    setForeground(DANGER);
                }
            }
            return this;
        }
    }

}
