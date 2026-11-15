package ru.bookshelf.exception;

/**
 * Введённые данные некорректны. Сообщение называет поле и причину.
 */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}