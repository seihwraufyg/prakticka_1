package com.example.crud.service;

import com.example.crud.dao.EntityDAO;
import com.example.crud.model.Entity;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class EntityService {
    private final EntityDAO dao;

    public EntityService(EntityDAO dao) {
        this.dao = Objects.requireNonNull(dao);
    }

    public Entity create(String name, String description) {
        String validName = validateName(name);
        String validDescription = validateDescription(description);
        Entity entity = new Entity(validName, validDescription);
        dao.save(entity);
        return entity;
    }

    public List<Entity> getAll() {
        return dao.findAll();
    }

    public Optional<Entity> getById(UUID id) {
        if (id == null) throw new IllegalArgumentException("ID не может быть пустым");
        return dao.findById(id);
    }

    public void update(UUID id, String name, String description) {
        if (id == null) throw new IllegalArgumentException("ID не может быть пустым");
        String validName = validateName(name);
        String validDescription = validateDescription(description);
        Entity entity = dao.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Запись не найдена"));
        entity.update(validName, validDescription);
        dao.update(entity);
    }

    public void delete(UUID id) {
        if (id == null) throw new IllegalArgumentException("ID не может быть пустым");
        dao.delete(id);
    }

    public List<Entity> search(String query, int page, int pageSize,
                               String sortBy, boolean ascending) {
        if (page < 0 || pageSize < 1) {
            throw new IllegalArgumentException("Некорректные параметры пагинации");
        }
        return dao.search(query == null ? "" : query.trim(),
                          page, pageSize, sortBy, ascending);
    }

    public long count(String query) {
        return dao.count(query == null ? "" : query.trim());
    }

    private String validateName(String name) {
        if (name == null) throw new IllegalArgumentException("Название обязательно");
        String value = name.trim();
        if (value.length() < 3 || value.length() > 50) {
            throw new IllegalArgumentException("Название должно содержать от 3 до 50 символов");
        }
        return value;
    }

    private String validateDescription(String description) {
        String value = description == null ? "" : description.trim();
        if (value.length() > 255) {
            throw new IllegalArgumentException("Описание не должно превышать 255 символов");
        }
        return value;
    }
}
