package ru.example.restaurant.infrastructure.jdbc;

import ru.example.restaurant.domain.model.Dish;
import ru.example.restaurant.domain.repository.DishRepository;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class PostgresDishRepository extends JdbcRepositorySupport implements DishRepository {
    @Override
    public List<Dish> findAll(String searchText) {
        String sql = "SELECT dish_id, name, category, price, available FROM dishes " +
                "WHERE (? = '' OR name ILIKE ? OR category ILIKE ?) ORDER BY category, name";
        String query = searchText == null ? "" : searchText.trim();
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, query);
            statement.setString(2, "%" + query + "%");
            statement.setString(3, "%" + query + "%");
            try (ResultSet result = statement.executeQuery()) {
                List<Dish> rows = new ArrayList<>();
                while (result.next()) rows.add(new Dish(result.getLong("dish_id"),
                        result.getString("name"), result.getString("category"),
                        result.getBigDecimal("price"), result.getBoolean("available")));
                return rows;
            }
        } catch (SQLException error) { throw translate(error); }
    }

    @Override
    public void add(Dish dish) {
        String sql = "INSERT INTO dishes(name, category, price, available) VALUES (?, ?, ?, ?)";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, dish);
            statement.executeUpdate();
        } catch (SQLException error) { throw translate(error); }
    }

    @Override
    public void update(Dish dish) {
        String sql = "UPDATE dishes SET name=?, category=?, price=?, available=? WHERE dish_id=?";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, dish);
            statement.setLong(5, dish.id());
            if (statement.executeUpdate() == 0) throw new DataAccessException(
                    "Блюдо не найдено. Обновите список и попробуйте снова.", null, null);
        } catch (SQLException error) { throw translate(error); }
    }

    @Override
    public void delete(long dishId) {
        String sql = "DELETE FROM dishes WHERE dish_id=?";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, dishId);
            if (statement.executeUpdate() == 0) throw new DataAccessException(
                    "Блюдо уже удалено. Обновите список.", null, null);
        } catch (SQLException error) { throw translate(error); }
    }

    private static void bind(PreparedStatement statement, Dish dish) throws SQLException {
        statement.setString(1, dish.name());
        statement.setString(2, dish.category());
        statement.setBigDecimal(3, dish.price());
        statement.setBoolean(4, dish.available());
    }
}
