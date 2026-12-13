package ru.bookshelf.service;

import ru.bookshelf.exception.BookNotFoundException;
import ru.bookshelf.exception.ValidationException;
import ru.bookshelf.model.Book;
import ru.bookshelf.model.SearchField;
import ru.bookshelf.model.SortField;
import ru.bookshelf.repository.BookRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Бизнес-логика: проверка данных, поиск и сортировка. Хранением занимается репозиторий,
 * вводом и выводом (консоль) занимается пользовательский интерфейс.
 * <p>
 * Ошибки: некорректные данные дают {@link ValidationException},
 * неизвестный ID даёт {@link BookNotFoundException}.
 */
public class BookService {

    private final BookRepository repository;
    private final BookValidator validator;

    public BookService(BookRepository repository, BookValidator validator) {
        this.repository = repository;
        this.validator = validator;
    }

    /** Проверяет книгу, сохраняет и возвращает её с присвоенным ID. */
    public Book addBook(Book book) {
        validator.validateBook(book);
        return repository.save(book);
    }

    public Book getBookById(int id) {
        return repository.getById(id);
    }

    public List<Book> getAllBooks() {
        return repository.findAll();
    }

    /** Заменяет данные книги с указанным ID: ID и положение в списке остаются прежними. */
    public Book updateBook(int id, Book newData) {
        validator.validateBook(newData);
        newData.setId(id);
        repository.update(newData); // BookNotFoundException, если книги с таким ID нет
        return newData;
    }

    public void deleteBook(int id) {
        repository.deleteById(id);
    }

    /** Ищет книги, у которых выбранное поле содержит запрос (часть слова, регистр не важен). */
    public List<Book> searchBooks(SearchField field, String query) {
        validator.validateSearchQuery(query);
        String needle = query.strip().toLowerCase();

        List<Book> found = new ArrayList<>();
        for (Book book : repository.findAll()) {
            String value = switch (field) {
                case TITLE -> book.getTitle();
                case AUTHOR -> book.getAuthor();
                case GENRE -> book.getGenre();
            };
            if (value.toLowerCase().contains(needle)) {
                found.add(book);
            }
        }
        return found;
    }

    /** Возвращает книги, отсортированные по полю. Порядок в хранилище не меняется. */
    public List<Book> getSortedBooks(SortField field) {
        List<Book> books = repository.findAll(); // это копия, сортировка не затрагивает хранилище
        Comparator<Book> comparator = switch (field) {
            case TITLE -> Comparator.comparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER);
            case AUTHOR -> Comparator.comparing(Book::getAuthor, String.CASE_INSENSITIVE_ORDER);
            case YEAR -> Comparator.comparingInt(Book::getPublicationYear);
        };
        books.sort(comparator); // сортировка устойчивая: равные книги остаются в порядке добавления
        return books;
    }
}