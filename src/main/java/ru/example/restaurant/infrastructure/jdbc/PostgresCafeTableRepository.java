package ru.example.restaurant.infrastructure.jdbc;

import ru.example.restaurant.domain.model.CafeTable;
import ru.example.restaurant.domain.repository.CafeTableRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class PostgresCafeTableRepository extends JdbcRepositorySupport implements CafeTableRepository {
    @Override
    public List<CafeTable> findAll() {
        String sql = "SELECT table_id, table_number, seats, status FROM cafe_tables ORDER BY table_number";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            List<CafeTable> rows = new ArrayList<>();
            while (result.next()) rows.add(new CafeTable(result.getLong("table_id"),
                    result.getInt("table_number"), result.getInt("seats"), result.getString("status")));
            return rows;
        } catch (SQLException error) { throw translate(error); }
    }
}
