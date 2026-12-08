package ru.example.restaurant;

import ru.example.restaurant.application.MenuService;
import ru.example.restaurant.application.RestaurantOverviewService;
import ru.example.restaurant.infrastructure.jdbc.PostgresCafeTableRepository;
import ru.example.restaurant.infrastructure.jdbc.PostgresDishRepository;
import ru.example.restaurant.infrastructure.jdbc.PostgresOrderRepository;
import ru.example.restaurant.presentation.MainWindow;
import ru.example.restaurant.presentation.theme.AppStyle;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class GuiMain {
    private GuiMain() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName()
                );
            } catch (Exception ignored) {

            }

            AppStyle.install();

            MenuService menuService =
                    new MenuService(new PostgresDishRepository());

            RestaurantOverviewService overviewService =
                    new RestaurantOverviewService(
                            new PostgresCafeTableRepository(),
                            new PostgresOrderRepository()
                    );

            MainWindow window =
                    new MainWindow(menuService, overviewService);

            window.setVisible(true);
        });
    }
}