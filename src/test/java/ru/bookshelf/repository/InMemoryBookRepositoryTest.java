package ru.bookshelf.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.bookshelf.exception.BookNotFoundException;
import ru.bookshelf.model.Book;
import ru.bookshelf.model.ReadingStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryBookRepositoryTest {

    private BookRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryBookRepository();
    }

    private static Book book(String title) {
        return new Book(title, "Автор", 2000, "Жанр", ReadingStatus.UNREAD);
    }

    private static List<Integer> ids(List<Book> books) {
        return books.stream().map(Book::getId).toList();
    }

    @Test
    void saveAssignsSequentialIds() {
        assertEquals(1, repository.save(book("Первая")).getId());
        assertEquals(2, repository.save(book("Вторая")).getId());
    }

    @Test
    void getByIdReturnsSavedBook() {
        Book saved = repository.save(book("Первая"));

        assertSame(saved, repository.getById(saved.getId()));
    }

    @Test
    void getByIdOfMissingBookThrows() {
        BookNotFoundException ex = assertThrows(BookNotFoundException.class, () -> repository.getById(42));

        assertEquals("Книга с ID 42 не найдена", ex.getMessage());
    }

    @Test
    void findAllKeepsInsertionOrderAndReturnsCopy() {
        repository.save(book("Первая"));
        repository.save(book("Вторая"));

        List<Book> all = repository.findAll();
        all.clear(); // изменяем полученный список

        assertEquals(List.of(1, 2), ids(repository.findAll())); // хранилище не изменилось
    }

    @Test
    void updateReplacesBookKeepingIdAndPosition() {
        repository.save(book("Первая"));
        repository.save(book("Вторая"));
        repository.save(book("Третья"));
        Book changed = new Book("Новая вторая", "Другой", 1999, "Драма", ReadingStatus.READ);
        changed.setId(2);

        repository.update(changed);

        assertSame(changed, repository.getById(2));
        assertEquals(List.of(1, 2, 3), ids(repository.findAll()));
    }

    @Test
    void updateOfMissingBookThrowsAndAddsNothing() {
        Book ghost = book("Нет такой");
        ghost.setId(99);

        assertThrows(BookNotFoundException.class, () -> repository.update(ghost));
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deleteRemovesBook() {
        repository.save(book("Первая"));
        repository.save(book("Вторая"));

        repository.deleteById(1);

        assertEquals(List.of(2), ids(repository.findAll()));
        assertThrows(BookNotFoundException.class, () -> repository.getById(1));
    }

    @Test
    void deleteOfMissingBookThrows() {
        assertThrows(BookNotFoundException.class, () -> repository.deleteById(5));
    }

    @Test
    void idsOfDeletedBooksAreNotReused() {
        repository.save(book("Первая"));
        repository.deleteById(1);

        assertEquals(2, repository.save(book("Вторая")).getId());
    }
}