package ru.bookshelf.repository;

import ru.bookshelf.exception.BookNotFoundException;
import ru.bookshelf.model.Book;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Хранилище в оперативной памяти. LinkedHashMap даёт быстрый поиск по ID
 * и сохраняет порядок добавления.
 */
public class InMemoryBookRepository implements BookRepository {

    private final Map<Integer, Book> books = new LinkedHashMap<>();
    private int nextId = 1; // счётчик только растёт, поэтому ID удалённых книг не повторяются

    @Override
    public Book save(Book book) {
        book.setId(nextId++);
        books.put(book.getId(), book);
        return book;
    }

    @Override
    public Book getById(int id) {
        checkExists(id);
        return books.get(id);
    }

    @Override
    public List<Book> findAll() {
        return new ArrayList<>(books.values());
    }

    @Override
    public void update(Book book) {
        checkExists(book.getId());
        books.put(book.getId(), book); // замена значения не меняет порядок в LinkedHashMap
    }

    @Override
    public void deleteById(int id) {
        checkExists(id);
        books.remove(id);
    }

    private void checkExists(int id) {
        if (!books.containsKey(id)) {
            throw new BookNotFoundException(id);
        }
    }
}