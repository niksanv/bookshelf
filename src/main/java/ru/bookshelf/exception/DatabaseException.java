package ru.bookshelf.exception;

/**
 * Ошибка при выполнении операции с базой данных.
 */
public class DatabaseException extends RuntimeException {

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}