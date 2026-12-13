package ru.bookshelf.service;

import org.junit.jupiter.api.Test;
import ru.bookshelf.exception.ValidationException;
import ru.bookshelf.model.Book;
import ru.bookshelf.model.ReadingStatus;

import java.time.Year;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookValidatorTest {

    private final BookValidator validator = new BookValidator();

    private static Book book(String title, String author, int year, String genre, ReadingStatus status) {
        return new Book(title, author, year, genre, status);
    }

    private ValidationException errorFor(Book book) {
        return assertThrows(ValidationException.class, () -> validator.validateBook(book));
    }

    @Test
    void acceptsValidBook() {
        assertDoesNotThrow(() -> validator.validateBook(
                book("Война и мир", "Лев Толстой", 1869, "Роман", ReadingStatus.UNREAD)));
    }

    @Test
    void rejectsEmptyTitle() {
        for (String title : new String[]{null, "", "   "}) {
            ValidationException ex = errorFor(book(title, "Автор", 2000, "Жанр", ReadingStatus.UNREAD));
            assertEquals("Название: не может быть пустым", ex.getMessage());
        }
    }

    @Test
    void rejectsEmptyAuthor() {
        for (String author : new String[]{null, "", "   "}) {
            ValidationException ex = errorFor(book("Название", author, 2000, "Жанр", ReadingStatus.UNREAD));
            assertEquals("Автор: не может быть пустым", ex.getMessage());
        }
    }

    @Test
    void rejectsEmptyGenre() {
        for (String genre : new String[]{null, "", "   "}) {
            ValidationException ex = errorFor(book("Название", "Автор", 2000, genre, ReadingStatus.UNREAD));
            assertEquals("Жанр: не может быть пустым", ex.getMessage());
        }
    }

    @Test
    void acceptsBoundaryYears() {
        int currentYear = Year.now().getValue();

        assertDoesNotThrow(() -> validator.validateBook(book("А", "Б", 1, "В", ReadingStatus.READ)));
        assertDoesNotThrow(() -> validator.validateBook(book("А", "Б", currentYear, "В", ReadingStatus.READ)));
    }

    @Test
    void rejectsYearOutsideRange() {
        int currentYear = Year.now().getValue();

        for (int year : new int[]{0, -500, currentYear + 1, 9999}) {
            ValidationException ex = errorFor(book("А", "Б", year, "В", ReadingStatus.READ));
            assertTrue(ex.getMessage().startsWith("Год публикации: должен быть от 1 до " + currentYear),
                    ex.getMessage());
            assertTrue(ex.getMessage().contains("введено " + year));
        }
    }

    @Test
    void rejectsMissingStatus() {
        ValidationException ex = errorFor(book("А", "Б", 2000, "В", null));

        assertEquals("Статус прочтения: не указан", ex.getMessage());
    }

    @Test
    void acceptsNonEmptySearchQuery() {
        assertDoesNotThrow(() -> validator.validateSearchQuery("война"));
    }

    @Test
    void rejectsEmptySearchQuery() {
        for (String query : new String[]{null, "", "   "}) {
            ValidationException ex = assertThrows(ValidationException.class,
                    () -> validator.validateSearchQuery(query));
            assertEquals("Поисковый запрос: не может быть пустым", ex.getMessage());
        }
    }
}