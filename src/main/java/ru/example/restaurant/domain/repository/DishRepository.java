package ru.example.restaurant.domain.repository;

import ru.example.restaurant.domain.model.Dish;
import java.util.List;

public interface DishRepository {
    List<Dish> findAll(String searchText);
    void add(Dish dish);
    void update(Dish dish);
    void delete(long dishId);
}
