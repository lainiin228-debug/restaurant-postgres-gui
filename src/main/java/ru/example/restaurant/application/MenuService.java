package ru.example.restaurant.application;

import ru.example.restaurant.domain.model.Dish;
import ru.example.restaurant.domain.repository.DishRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/** Применяет проверки предметной области перед вызовом хранилища. */
public final class MenuService {
    private final DishRepository dishes;

    public MenuService(DishRepository dishes) {
        this.dishes = Objects.requireNonNull(dishes);
    }

    public List<Dish> findDishes(String query) {
        return dishes.findAll(query == null ? "" : query.trim());
    }

    public void addDish(String name, String category, BigDecimal price, boolean available) {
        dishes.add(createDish(0, name, category, price, available));
    }

    public void updateDish(long id, String name, String category, BigDecimal price, boolean available) {
        if (id <= 0) throw new IllegalArgumentException("Некорректный номер блюда.");
        dishes.update(createDish(id, name, category, price, available));
    }

    public void deleteDish(long id) {
        if (id <= 0) throw new IllegalArgumentException("Сначала выберите блюдо.");
        dishes.delete(id);
    }

    private static Dish createDish(long id, String name, String category,
                                   BigDecimal price, boolean available) {
        String cleanName = name == null ? "" : name.trim();
        String cleanCategory = category == null ? "" : category.trim();
        if (cleanName.isEmpty()) throw new IllegalArgumentException("Введите название блюда.");
        if (cleanCategory.isEmpty()) throw new IllegalArgumentException("Укажите категорию блюда.");
        if (price == null || price.signum() <= 0)
            throw new IllegalArgumentException("Цена должна быть больше нуля.");
        return new Dish(id, cleanName, cleanCategory, price, available);
    }
}
