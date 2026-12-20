package com.example.crud.dao;

import com.example.crud.model.Entity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EntityDAO {
    void save(Entity entity);
    Optional<Entity> findById(UUID id);
    List<Entity> findAll();
    void update(Entity entity);
    void delete(UUID id);
    List<Entity> search(String query, int page, int pageSize, String sortBy, boolean ascending);
    long count(String query);
}
