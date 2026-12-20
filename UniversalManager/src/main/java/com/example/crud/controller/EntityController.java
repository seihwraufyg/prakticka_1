package com.example.crud.controller;

import com.example.crud.model.Entity;
import com.example.crud.service.EntityService;

import java.util.List;
import java.util.UUID;

public class EntityController {
    private final EntityService service;

    public EntityController(EntityService service) {
        this.service = service;
    }

    public Entity create(String name, String description) {
        return service.create(name, description);
    }

    public void update(UUID id, String name, String description) {
        service.update(id, name, description);
    }

    public void delete(UUID id) {
        service.delete(id);
    }

    public List<Entity> search(String query, int page, int pageSize,
                               String sortBy, boolean ascending) {
        return service.search(query, page, pageSize, sortBy, ascending);
    }

    public long count(String query) {
        return service.count(query);
    }
}
