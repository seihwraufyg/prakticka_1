
package com.example.crud.dao;

import com.example.crud.database.ConnectionProvider;
import com.example.crud.model.Entity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EntityDAOImplTest {

    private EntityDAO dao;
    private String url;
    private Connection keeper;

    @BeforeEach
    void setUp() throws Exception {
        url = "jdbc:sqlite:file:test-" + UUID.randomUUID()
                + "?mode=memory&cache=shared";

        ConnectionProvider provider =
                () -> DriverManager.getConnection(url);

        dao = new EntityDAOImpl(provider);

        // Держим соединение открытым, чтобы база не уничтожалась
        keeper = provider.getConnection();

        try (Statement statement = keeper.createStatement()) {
            statement.execute("""
                CREATE TABLE entities (
                    id TEXT PRIMARY KEY,
                    name TEXT NOT NULL,
                    description TEXT NOT NULL,
                    created_at TEXT NOT NULL,
                    updated_at TEXT NOT NULL
                )
                """);
        }
    }

    @AfterEach
    void tearDown() throws Exception {
        if (keeper != null && !keeper.isClosed()) {
            keeper.close();
        }
    }

    @Test
    void savesFindsUpdatesSearchesAndDeletes() {
        Entity entity = new Entity("First record", "Description");
        dao.save(entity);

        assertTrue(dao.findById(entity.getId()).isPresent());
        assertEquals(1, dao.findAll().size());
        assertEquals(1, dao.count("first"));
        assertEquals(1,
                dao.search("FIRST", 0, 10, "name", true).size());

        entity.update("Updated record", "Changed");
        dao.update(entity);

        assertEquals(
                "Updated record",
                dao.findById(entity.getId()).orElseThrow().getName()
        );

        dao.delete(entity.getId());

        assertTrue(dao.findAll().isEmpty());
        assertEquals(0, dao.count(""));
    }

    @Test
    void returnsEmptyWhenIdDoesNotExist() {
        assertTrue(dao.findById(UUID.randomUUID()).isEmpty());
    }

    @Test
    void rejectsInvalidPagination() {
        assertThrows(IllegalArgumentException.class,
                () -> dao.search("", -1, 10, "name", true));

        assertThrows(IllegalArgumentException.class,
                () -> dao.search("", 0, 0, "name", true));
    }

    @Test
    void rejectsUpdatingMissingEntity() {
        Entity entity = new Entity("Valid name", "");

        assertThrows(IllegalArgumentException.class,
                () -> dao.update(entity));
    }

    @Test
    void rejectsDeletingMissingEntity() {
        assertThrows(IllegalArgumentException.class,
                () -> dao.delete(UUID.randomUUID()));
    }
}
