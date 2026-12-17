package ru.bookshelf.dto;

import ru.bookshelf.model.Book;
import ru.bookshelf.model.ReadingStatus;

/**
 * Данные книги, получаемые от клиента через HTTP-запрос.
 */
public record BookRequest(
        String title,
        String author,
        int publicationYear,
        String genre,
        ReadingStatus readingStatus
) {

    /**
     * Преобразует DTO в объект нашей модели Book.
     */
    public Book toBook() {
        return new Book(
                title,
                author,
                publicationYear,
                genre,
                readingStatus
        );
    }
}
