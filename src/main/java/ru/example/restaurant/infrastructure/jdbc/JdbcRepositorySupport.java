package ru.example.restaurant.infrastructure.jdbc;

import ru.example.restaurant.DBConnection;
import java.sql.Connection;
import java.sql.SQLException;

abstract class JdbcRepositorySupport {
    protected Connection openConnection() throws SQLException {
        return DBConnection.getConnection();
    }

    protected DataAccessException translate(SQLException error) {
        String message = switch (error.getSQLState() == null ? "" : error.getSQLState()) {
            case "23503" -> "Нельзя удалить запись, на которую ссылается заказ.";
            case "23514" -> "Данные не прошли проверку базы. Проверьте цену и другие ограничения.";
            default -> "Не удалось выполнить операцию с базой данных: " + error.getMessage();
        };
        return new DataAccessException(message, error.getSQLState(), error);
    }
}
