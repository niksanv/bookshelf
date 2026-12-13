package ru.bookshelf.repository;

import ru.bookshelf.exception.BookNotFoundException;
import ru.bookshelf.model.Book;

import java.util.List;

/**
 * Хранилище книг. Только хранит и выдаёт данные, без проверок и поиска.
 * Все методы, которым передают ID, бросают {@link BookNotFoundException}, если книги нет.
 */
public interface BookRepository {

    /** Сохраняет новую книгу, присваивая ей уникальный ID (1, 2, 3...). Использованные ID не повторяются. */
    Book save(Book book);

    /** Возвращает книгу по ID. */
    Book getById(int id);

    /** Возвращает новый список всех книг в порядке добавления. Изменение списка хранилище не затрагивает. */
    List<Book> findAll();

    /** Заменяет сохранённую книгу с тем же ID. ID и положение книги в списке сохраняются. */
    void update(Book book);

    /** Удаляет книгу по ID. */
    void deleteById(int id);
}