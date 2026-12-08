package ru.example.restaurant.presentation;

import ru.example.restaurant.application.MenuService;
import ru.example.restaurant.application.RestaurantOverviewService;
import ru.example.restaurant.domain.model.CafeTable;
import ru.example.restaurant.domain.model.OrderSummary;
import ru.example.restaurant.presentation.model.CafeTableTableModel;
import ru.example.restaurant.presentation.model.OrderTableModel;
import ru.example.restaurant.presentation.panel.MenuPanel;
import ru.example.restaurant.presentation.panel.ReadOnlyDataPanel;
import ru.example.restaurant.presentation.theme.AppStyle;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Dimension;

public final class MainWindow extends JFrame {
    public MainWindow(MenuService menuService, RestaurantOverviewService overviewService) {
        super("Ресторан — меню, столики и заказы");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(AppStyle.WINDOW_MIN_WIDTH, AppStyle.WINDOW_MIN_HEIGHT));
        setSize(AppStyle.WINDOW_WIDTH, AppStyle.WINDOW_HEIGHT);
        setLocationRelativeTo(null);
        getContentPane().setBackground(AppStyle.BACKGROUND);
        setLayout(new BorderLayout());
        add(createHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Меню", new MenuPanel(menuService));
        tabs.addTab("Столики", new ReadOnlyDataPanel<CafeTable>(
                new CafeTableTableModel(), overviewService::getTables));
        tabs.addTab("Заказы", new ReadOnlyDataPanel<OrderSummary>(
                new OrderTableModel(), overviewService::getOrders));
        tabs.setBorder(BorderFactory.createEmptyBorder(0, AppStyle.PAGE_PADDING,
                AppStyle.TABS_BOTTOM_PADDING, AppStyle.PAGE_PADDING));
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setBackground(AppStyle.BACKGROUND);
        header.setBorder(BorderFactory.createEmptyBorder(AppStyle.HEADER_TOP_PADDING,
                AppStyle.HEADER_HORIZONTAL_PADDING, AppStyle.HEADER_BOTTOM_PADDING,
                AppStyle.HEADER_HORIZONTAL_PADDING));
        header.add(AppStyle.title("Управление рестораном"), BorderLayout.NORTH);
        JLabel subtitle = AppStyle.mutedLabel("Меню блюд, столики и заказы в одном окне");
        header.add(subtitle, BorderLayout.SOUTH);
        return header;
    }
}
