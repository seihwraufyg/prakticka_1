package com.example.crud.dao;

import com.example.crud.database.ConnectionProvider;
import com.example.crud.database.DatabaseConnection;
import com.example.crud.model.Entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class EntityDAOImpl implements EntityDAO {
    private final ConnectionProvider connectionProvider;

    public EntityDAOImpl() {
        this(DatabaseConnection::getConnection);
    }

    public EntityDAOImpl(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    @Override
    public void save(Entity entity) {
        String sql = """
            INSERT INTO entities(id, name, description, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?)
            """;
        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, entity.getId().toString());
            statement.setString(2, entity.getName());
            statement.setString(3, entity.getDescription());
            statement.setString(4, entity.getCreatedAt().toString());
            statement.setString(5, entity.getUpdatedAt().toString());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка сохранения записи", e);
        }
    }

    @Override
    public Optional<Entity> findById(UUID id) {
        String sql = "SELECT * FROM entities WHERE id = ?";
        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id.toString());
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка поиска записи", e);
        }
    }

    @Override
    public List<Entity> findAll() {
        String sql = "SELECT * FROM entities ORDER BY created_at DESC";
        List<Entity> result = new ArrayList<>();
        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) result.add(mapRow(rs));
            return result;
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка получения записей", e);
        }
    }

    @Override
    public void update(Entity entity) {
        String sql = """
            UPDATE entities SET name = ?, description = ?, updated_at = ?
            WHERE id = ?
            """;
        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, entity.getName());
            statement.setString(2, entity.getDescription());
            statement.setString(3, entity.getUpdatedAt().toString());
            statement.setString(4, entity.getId().toString());
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException("Запись не найдена: " + entity.getId());
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка обновления записи", e);
        }
    }

    @Override
    public void delete(UUID id) {
        String sql = "DELETE FROM entities WHERE id = ?";
        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, id.toString());
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException("Запись не найдена: " + id);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка удаления записи", e);
        }
    }

    @Override
    public List<Entity> search(String query, int page, int pageSize,
                               String sortBy, boolean ascending) {
        if (page < 0 || pageSize < 1) {
            throw new IllegalArgumentException("Некорректные параметры пагинации");
        }

        String sortColumn = switch (sortBy == null ? "" : sortBy) {
            case "name" -> "name COLLATE NOCASE";
            case "created_at" -> "created_at";
            case "updated_at" -> "updated_at";
            default -> "created_at";
        };
        String direction = ascending ? "ASC" : "DESC";
        String sql = """
            SELECT * FROM entities
            WHERE name LIKE ? COLLATE NOCASE
            ORDER BY %s %s
            LIMIT ? OFFSET ?
            """.formatted(sortColumn, direction);

        List<Entity> result = new ArrayList<>();
        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + (query == null ? "" : query.trim()) + "%");
            statement.setInt(2, pageSize);
            statement.setInt(3, Math.multiplyExact(page, pageSize));
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка поиска записей", e);
        }
    }

    @Override
    public long count(String query) {
        String sql = "SELECT COUNT(*) FROM entities WHERE name LIKE ? COLLATE NOCASE";
        try (Connection connection = connectionProvider.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "%" + (query == null ? "" : query.trim()) + "%");
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка подсчёта записей", e);
        }
    }

    private Entity mapRow(ResultSet rs) throws SQLException {
        return new Entity(
            UUID.fromString(rs.getString("id")),
            rs.getString("name"),
            rs.getString("description"),
            LocalDateTime.parse(rs.getString("created_at")),
            LocalDateTime.parse(rs.getString("updated_at"))
        );
    }
}
