package ru.example.restaurant.infrastructure.jdbc;

import ru.example.restaurant.domain.model.OrderSummary;
import ru.example.restaurant.domain.repository.OrderRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class PostgresOrderRepository extends JdbcRepositorySupport implements OrderRepository {
    @Override
    public List<OrderSummary> findAll() {
        String sql = "SELECT o.order_id, o.created_at, o.status, t.table_number, " +
                "COALESCE(SUM(i.quantity * i.unit_price), 0) AS total " +
                "FROM orders o LEFT JOIN cafe_tables t ON t.table_id=o.table_id " +
                "LEFT JOIN order_items i ON i.order_id=o.order_id " +
                "GROUP BY o.order_id, t.table_number ORDER BY o.created_at DESC";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<OrderSummary> rows = new ArrayList<>();
            while (result.next()) {
                Object rawTable = result.getObject("table_number");
                rows.add(new OrderSummary(result.getLong("order_id"),
                        rawTable == null ? null : ((Number) rawTable).intValue(),
                        result.getTimestamp("created_at").toLocalDateTime(),
                        result.getString("status"), result.getBigDecimal("total")));
            }
            return rows;
        } catch (SQLException error) { throw translate(error); }
    }
}
