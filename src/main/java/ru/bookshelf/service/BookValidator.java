package ru.bookshelf.service;

import ru.bookshelf.exception.ValidationException;
import ru.bookshelf.model.Book;

import java.time.Year;

/**
 * Все правила проверки данных в одном месте.
 * При нарушении бросает {@link ValidationException} с названием поля и причиной.
 */
public class BookValidator {

    private static final int MIN_YEAR = 1;

    /** Название, автор и жанр не пустые, год от 1 до текущего, статус указан. */
    public void validateBook(Book book) {
        checkNotBlank("Название", book.getTitle());
        checkNotBlank("Автор", book.getAuthor());
        checkNotBlank("Жанр", book.getGenre());

        int maxYear = Year.now().getValue();
        int year = book.getPublicationYear();
        if (year < MIN_YEAR || year > maxYear) {
            throw new ValidationException("Год публикации: должен быть от " + MIN_YEAR
                    + " до " + maxYear + " (введено " + year + ")");
        }

        if (book.getReadingStatus() == null) {
            throw new ValidationException("Статус прочтения: не указан");
        }
    }

    /** Поисковый запрос не должен быть пустым. */
    public void validateSearchQuery(String query) {
        checkNotBlank("Поисковый запрос", query);
    }

    private void checkNotBlank(String fieldName, String value) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + ": не может быть пустым");
        }
    }
}