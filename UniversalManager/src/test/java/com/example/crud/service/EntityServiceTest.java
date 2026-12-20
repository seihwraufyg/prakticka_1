package com.example.crud.service;

import com.example.crud.dao.EntityDAO;
import com.example.crud.model.Entity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EntityServiceTest {
    private EntityDAO dao;
    private EntityService service;

    @BeforeEach
    void setUp() {
        dao = mock(EntityDAO.class);
        service = new EntityService(dao);
    }

    @Test
    void createTrimsValuesAndSaves() {
        Entity result = service.create("  Alpha item  ", "  details  ");
        assertEquals("Alpha item", result.getName());
        assertEquals("details", result.getDescription());
        assertNotNull(result.getId());
        verify(dao).save(result);
    }

    @Test
    void createAllowsNullDescription() {
        Entity result = service.create("Alpha item", null);
        assertEquals("", result.getDescription());
    }

    @Test
    void createRejectsNullName() {
        assertThrows(IllegalArgumentException.class, () -> service.create(null, ""));
        verifyNoInteractions(dao);
    }

    @Test
    void createRejectsShortName() {
        assertThrows(IllegalArgumentException.class, () -> service.create("ab", ""));
    }

    @Test
    void createRejectsLongName() {
        assertThrows(IllegalArgumentException.class, () -> service.create("x".repeat(51), ""));
    }

    @Test
    void createRejectsLongDescription() {
        assertThrows(IllegalArgumentException.class, () -> service.create("Valid name", "x".repeat(256)));
    }

    @Test
    void getByIdRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> service.getById(null));
    }

    @Test
    void getByIdDelegatesToDao() {
        UUID id = UUID.randomUUID();
        when(dao.findById(id)).thenReturn(Optional.empty());
        assertTrue(service.getById(id).isEmpty());
        verify(dao).findById(id);
    }

    @Test
    void updateChangesExistingEntity() {
        UUID id = UUID.randomUUID();
        LocalDateTime created = LocalDateTime.now().minusDays(1);
        Entity entity = new Entity(id, "Old name", "Old description", created, created);
        when(dao.findById(id)).thenReturn(Optional.of(entity));

        service.update(id, "New name", "New description");

        assertEquals("New name", entity.getName());
        assertEquals("New description", entity.getDescription());
        assertEquals(created, entity.getCreatedAt());
        assertFalse(entity.getUpdatedAt().isBefore(created));
        verify(dao).update(entity);
    }

    @Test
    void updateRejectsMissingEntity() {
        UUID id = UUID.randomUUID();
        when(dao.findById(id)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class,
            () -> service.update(id, "Valid name", ""));
        verify(dao, never()).update(any());
    }

    @Test
    void updateRejectsNullId() {
        assertThrows(IllegalArgumentException.class,
            () -> service.update(null, "Valid name", ""));
    }

    @Test
    void deleteRejectsNullId() {
        assertThrows(IllegalArgumentException.class, () -> service.delete(null));
    }

    @Test
    void deleteDelegatesToDao() {
        UUID id = UUID.randomUUID();
        service.delete(id);
        verify(dao).delete(id);
    }

    @Test
    void searchValidatesPagination() {
        assertThrows(IllegalArgumentException.class,
            () -> service.search("", -1, 10, "name", true));
        assertThrows(IllegalArgumentException.class,
            () -> service.search("", 0, 0, "name", true));
    }

    @Test
    void searchNormalizesNullQuery() {
        service.search(null, 0, 10, "name", true);
        verify(dao).search("", 0, 10, "name", true);
    }

    @Test
    void countNormalizesNullQuery() {
        when(dao.count("")).thenReturn(0L);
        assertEquals(0L, service.count(null));
        verify(dao).count("");
    }
}
