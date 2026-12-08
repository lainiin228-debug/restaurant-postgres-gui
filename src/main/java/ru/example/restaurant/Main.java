package ru.example.restaurant;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Scanner;

public class Main {
    private static final Scanner INPUT = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("Управление кафе — PostgreSQL");
        while (true) {
            printMenu();
            int action = readInt("Выберите пункт: ");
            try {
                switch (action) {
                    case 1 -> listDishes();
                    case 2 -> searchDishes();
                    case 3 -> addDish();
                    case 4 -> updateDish();
                    case 5 -> deleteDish();
                    case 6 -> listTables();
                    case 7 -> listOrders();
                    case 0 -> { System.out.println("До свидания!"); return; }
                    default -> System.out.println("Нет такого пункта меню.");
                }
            } catch (SQLException e) {
                System.err.println("Ошибка базы данных: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.err.println("Некорректные данные: " + e.getMessage());
            }
            System.out.println();
        }
    }

    private static void printMenu() {
        System.out.println("\n1. Все блюда  2. Поиск блюда  3. Добавить блюдо");
        System.out.println("4. Изменить блюдо  5. Удалить блюдо  6. Столики  7. Заказы  0. Выход");
    }

    private static void listDishes() throws SQLException {
        String sql = "SELECT dish_id, name, category, price, available FROM dishes ORDER BY dish_id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            System.out.println("ID | Название | Категория | Цена | Доступно");
            while (rs.next()) printDish(rs);
        }
    }

    private static void searchDishes() throws SQLException {
        String term = readLine("Часть названия или категория: ");
        String sql = "SELECT dish_id, name, category, price, available FROM dishes " +
                "WHERE name ILIKE ? OR category ILIKE ? ORDER BY name";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + term + "%");
            ps.setString(2, "%" + term + "%");
            try (ResultSet rs = ps.executeQuery()) {
                boolean found = false;
                while (rs.next()) { printDish(rs); found = true; }
                if (!found) System.out.println("Ничего не найдено.");
            }
        }
    }

    private static void addDish() throws SQLException {
        String sql = "INSERT INTO dishes(name, category, price, available) VALUES (?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, readRequired("Название: "));
            ps.setString(2, readRequired("Категория: "));
            ps.setBigDecimal(3, readPrice("Цена: "));
            ps.setBoolean(4, readBoolean("Доступно (д/н): "));
            System.out.println(ps.executeUpdate() == 1 ? "Блюдо добавлено." : "Добавление не выполнено.");
        }
    }

    private static void updateDish() throws SQLException {
        String sql = "UPDATE dishes SET name = ?, category = ?, price = ?, available = ? WHERE dish_id = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, readRequired("Новое название: "));
            ps.setString(2, readRequired("Новая категория: "));
            ps.setBigDecimal(3, readPrice("Новая цена: "));
            ps.setBoolean(4, readBoolean("Доступно (д/н): "));
            ps.setInt(5, readInt("ID блюда: "));
            System.out.println(ps.executeUpdate() == 1 ? "Блюдо обновлено." : "Блюдо с таким ID не найдено.");
        }
    }

    private static void deleteDish() throws SQLException {
        String sql = "DELETE FROM dishes WHERE dish_id = ?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, readInt("ID блюда для удаления: "));
            System.out.println(ps.executeUpdate() == 1 ? "Блюдо удалено." : "Блюдо с таким ID не найдено.");
        }
    }

    private static void listTables() throws SQLException {
        String sql = "SELECT table_id, table_number, seats, status FROM cafe_tables ORDER BY table_number";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("Столик | Мест | Статус");
            while (rs.next()) System.out.printf("%d | %d | %s%n", rs.getInt("table_number"), rs.getInt("seats"), rs.getString("status"));
        }
    }

    private static void listOrders() throws SQLException {
        String sql = "SELECT o.order_id, o.created_at, o.status, t.table_number, " +
                "COALESCE(SUM(oi.quantity * oi.unit_price), 0) AS total " +
                "FROM orders o LEFT JOIN cafe_tables t ON t.table_id=o.table_id " +
                "LEFT JOIN order_items oi ON oi.order_id=o.order_id " +
                "GROUP BY o.order_id, t.table_number ORDER BY o.order_id";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("ID заказа | Создан | Статус | Столик | Сумма");
            while (rs.next()) System.out.printf("%d | %s | %s | %s | %s%n", rs.getInt("order_id"),
                    rs.getTimestamp("created_at"), rs.getString("status"),
                    rs.getObject("table_number") == null ? "—" : rs.getInt("table_number"), rs.getBigDecimal("total"));
        }
    }

    private static void printDish(ResultSet rs) throws SQLException {
        System.out.printf("%d | %s | %s | %s | %s%n", rs.getInt("dish_id"), rs.getString("name"),
                rs.getString("category"), rs.getBigDecimal("price"), rs.getBoolean("available") ? "да" : "нет");
    }

    private static int readInt(String prompt) {
        try { return Integer.parseInt(readLine(prompt)); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("ожидалось целое число."); }
    }

    private static BigDecimal readPrice(String prompt) {
        try {
            BigDecimal value = new BigDecimal(readLine(prompt).replace(',', '.'));
            if (value.signum() <= 0) throw new NumberFormatException();
            return value;
        } catch (NumberFormatException e) { throw new IllegalArgumentException("цена должна быть положительным числом."); }
    }

    private static boolean readBoolean(String prompt) {
        String value = readLine(prompt).trim().toLowerCase();
        if (value.equals("д") || value.equals("да") || value.equals("y") || value.equals("yes")) return true;
        if (value.equals("н") || value.equals("нет") || value.equals("n") || value.equals("no")) return false;
        throw new IllegalArgumentException("введите д или н.");
    }

    private static String readRequired(String prompt) {
        String value = readLine(prompt).trim();
        if (value.isEmpty()) throw new IllegalArgumentException("поле не может быть пустым.");
        return value;
    }

    private static String readLine(String prompt) { System.out.print(prompt); return INPUT.nextLine(); }
}
