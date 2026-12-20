package com.example.crud.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Entity {
    private final UUID id;
    private final LocalDateTime createdAt;
    private String name;
    private String description;
    private LocalDateTime updatedAt;

    public Entity(String name, String description) {
        this(UUID.randomUUID(), name, description, LocalDateTime.now(), LocalDateTime.now());
    }

    public Entity(UUID id, String name, String description,
                  LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = Objects.requireNonNull(name, "name");
        this.description = description == null ? "" : description;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void update(String name, String description) {
        this.name = Objects.requireNonNull(name, "name");
        this.description = description == null ? "" : description;
        this.updatedAt = LocalDateTime.now();
    }
}
