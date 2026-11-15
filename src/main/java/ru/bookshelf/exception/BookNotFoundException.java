package ru.bookshelf.exception;

/**
 * Книги с таким ID нет в хранилище.
 */
public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(int id) {
        super("Книга с ID " + id + " не найдена");
    }
}