package com.example.catalog;

import com.example.catalog.dto.BookRequestDTO;
import com.example.catalog.dto.BookResponseDTO;
import com.example.catalog.service.BookNotFoundException;
import com.example.catalog.service.BookService;
import com.example.catalog.service.InvalidBookException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
public class BookServiceTest {

    @Autowired
    private BookService service;

    private final BookRequestDTO ddd = new BookRequestDTO("978-1", "DDD", "Evans", 2003);

    @Test
    void createStoresTheBookWithAnIncrementalId() {
        BookResponseDTO first = service.create(ddd);
        BookResponseDTO second = service.create(new BookRequestDTO("978-2", "TDD", "Beck", 2002));
        assertNotNull(first.id());
        assertTrue(second.id() > first.id());
        assertEquals(first, service.get(first.id()));
    }

    @Test
    void listKeepsInsertionOrder() {
        BookResponseDTO first = service.create(ddd);
        BookResponseDTO second = service.create(new BookRequestDTO("978-2", "TDD", "Beck", 2002));
        assertEquals(List.of(first.id(), second.id()),
                service.list().stream().map(BookResponseDTO::id).toList());
    }

    @Test
    void updateKeepsTheRouteId() {
        Long id = service.create(ddd).id();
        BookResponseDTO updated = service.update(id,
                new BookRequestDTO("978-1", "DDD 2.ª ed.", "Evans", 2004));
        assertEquals(id, updated.id());
        assertEquals("DDD 2.ª ed.", updated.title());
        assertEquals(updated, service.get(id));
    }

    @Test
    void deleteRemovesOnlyThatBook() {
        Long firstId = service.create(ddd).id();
        Long secondId = service.create(new BookRequestDTO("978-2", "TDD", "Beck", 2002)).id();
        service.delete(firstId);
        assertEquals(1, service.list().size());
        assertThrows(BookNotFoundException.class, () -> service.get(firstId));
        assertNotNull(service.get(secondId));
    }

    @Test
    void getThrowsWhenMissing() {
        assertThrows(BookNotFoundException.class, () -> service.get(99L));
    }

    @Test
    void deleteThrowsWhenMissing() {
        assertThrows(BookNotFoundException.class, () -> service.delete(99L));
    }

    @Test
    void updateThrowsWhenMissing() {
        assertThrows(BookNotFoundException.class, () -> service.update(99L, ddd));
    }

    @Test
    void createRejectsBlankTitle() {
        assertThrows(InvalidBookException.class,
                () -> service.create(new BookRequestDTO("978-1", " ", "Evans", 2003)));
    }

    @Test
    void createRejectsNegativeYear() {
        assertThrows(InvalidBookException.class,
                () -> service.create(new BookRequestDTO("978-1", "DDD", "Evans", -1)));
    }

    @Test
    void rejectedCreateStoresNothing() {
        assertThrows(InvalidBookException.class,
                () -> service.create(new BookRequestDTO("978-1", "DDD", "Evans", -1)));
        assertTrue(service.list().isEmpty());
    }
}
