package ru.example.restaurant.domain.repository;

import ru.example.restaurant.domain.model.CafeTable;
import java.util.List;

public interface CafeTableRepository {
    List<CafeTable> findAll();
}
