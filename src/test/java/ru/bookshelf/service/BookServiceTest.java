package ru.bookshelf.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.bookshelf.exception.BookNotFoundException;
import ru.bookshelf.exception.ValidationException;
import ru.bookshelf.model.Book;
import ru.bookshelf.model.ReadingStatus;
import ru.bookshelf.model.SearchField;
import ru.bookshelf.model.SortField;
import ru.bookshelf.repository.BookRepository;
import ru.bookshelf.repository.InMemoryBookRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Сервис проверяется вместе с настоящими репозиторием и валидатором.
 */
class BookServiceTest {

    private BookRepository repository;
    private BookService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryBookRepository();
        service = new BookService(repository, new BookValidator());
    }

    private static Book book(String title, String author, int year, String genre) {
        return new Book(title, author, year, genre, ReadingStatus.UNREAD);
    }

    private static List<Integer> ids(List<Book> books) {
        return books.stream().map(Book::getId).toList();
    }

    // ---------- добавление ----------

    @Test
    void addBookAssignsSequentialIds() {
        Book first = service.addBook(book("Война и мир", "Лев Толстой", 1869, "Роман"));
        Book second = service.addBook(book("Анна Каренина", "Лев Толстой", 1877, "Роман"));

        assertEquals(1, first.getId());
        assertEquals(2, second.getId());
        assertSame(first, service.getBookById(1));
    }

    @Test
    void invalidBookIsNotSavedAndDoesNotConsumeId() {
        assertThrows(ValidationException.class, () -> service.addBook(book("", "Автор", 2000, "Жанр")));

        assertTrue(service.getAllBooks().isEmpty());
        assertEquals(1, service.addBook(book("Дюна", "Герберт", 1965, "Фантастика")).getId());
    }

    // ---------- получение ----------

    @Test
    void getBookByIdOfMissingBookThrowsNotFound() {
        assertThrows(BookNotFoundException.class, () -> service.getBookById(42));
        assertThrows(BookNotFoundException.class, () -> service.getBookById(0));
        assertThrows(BookNotFoundException.class, () -> service.getBookById(-1));
    }

    @Test
    void getAllBooksKeepsInsertionOrder() {
        service.addBook(book("Б", "А", 2000, "Ж"));
        service.addBook(book("А", "Б", 1990, "Ж"));

        assertEquals(List.of(1, 2), ids(service.getAllBooks()));
    }

    // ---------- редактирование ----------

    @Test
    void updateReplacesDataKeepingIdAndPosition() {
        service.addBook(book("Первая", "А", 2001, "Ж"));
        service.addBook(book("Вторая", "Б", 2002, "Ж"));
        service.addBook(book("Третья", "В", 2003, "Ж"));

        Book updated = service.updateBook(2,
                new Book("Новая вторая", "Новый автор", 1999, "Драма", ReadingStatus.READ));

        assertEquals(2, updated.getId());
        assertEquals("Новая вторая", updated.getTitle());
        assertEquals(ReadingStatus.READ, updated.getReadingStatus());
        assertSame(updated, service.getBookById(2));
        assertEquals(List.of(1, 2, 3), ids(service.getAllBooks()));
    }

    @Test
    void updateDoesNotCreateNewBook() {
        service.addBook(book("Первая", "А", 2001, "Ж"));

        service.updateBook(1, book("Другая", "Б", 2002, "З"));

        assertEquals(1, service.getAllBooks().size());
        assertEquals(2, service.addBook(book("Новая", "В", 2003, "И")).getId());
    }

    @Test
    void updateWithInvalidDataKeepsStoredBookUnchanged() {
        Book original = service.addBook(book("Первая", "А", 2001, "Ж"));

        assertThrows(ValidationException.class, () -> service.updateBook(1, book("", "А", 2001, "Ж")));

        assertSame(original, service.getBookById(1));
    }

    @Test
    void updateOfMissingBookThrowsNotFoundAndAddsNothing() {
        assertThrows(BookNotFoundException.class, () -> service.updateBook(7, book("А", "Б", 2000, "В")));

        assertTrue(service.getAllBooks().isEmpty());
    }

    // ---------- удаление ----------

    @Test
    void deleteRemovesBookAndIdIsNotReused() {
        service.addBook(book("Первая", "А", 2001, "Ж"));
        service.addBook(book("Вторая", "Б", 2002, "Ж"));

        service.deleteBook(1);

        assertEquals(List.of(2), ids(service.getAllBooks()));
        assertEquals(3, service.addBook(book("Третья", "В", 2003, "Ж")).getId());
    }

    @Test
    void deleteOfMissingBookThrowsNotFound() {
        assertThrows(BookNotFoundException.class, () -> service.deleteBook(5));
    }

    // ---------- поиск ----------

    private void addSearchFixtures() {
        service.addBook(book("Война и мир", "Лев Толстой", 1869, "Роман"));
        service.addBook(book("Анна Каренина", "Лев Толстой", 1877, "Роман"));
        service.addBook(book("Мастер и Маргарита", "Михаил Булгаков", 1967, "Фантастика"));
    }

    @Test
    void searchByTitleIsCaseInsensitiveAndPartial() {
        addSearchFixtures();

        assertEquals(List.of(1), ids(service.searchBooks(SearchField.TITLE, "ВОЙНА")));
        assertEquals(List.of(3), ids(service.searchBooks(SearchField.TITLE, "марг")));
    }

    @Test
    void searchByAuthorAndGenre() {
        addSearchFixtures();

        assertEquals(List.of(1, 2), ids(service.searchBooks(SearchField.AUTHOR, "толст")));
        assertEquals(List.of(3), ids(service.searchBooks(SearchField.GENRE, "ФАНТАСТ")));
    }

    @Test
    void searchLooksOnlyInSelectedFieldAndIgnoresSpacesAroundQuery() {
        addSearchFixtures();

        assertTrue(service.searchBooks(SearchField.TITLE, "Толстой").isEmpty());
        assertEquals(List.of(1), ids(service.searchBooks(SearchField.TITLE, "  война  ")));
    }

    @Test
    void searchWithoutMatchesReturnsEmptyList() {
        addSearchFixtures();

        assertTrue(service.searchBooks(SearchField.TITLE, "хоббит").isEmpty());
    }

    @Test
    void searchWithEmptyQueryThrowsValidation() {
        assertThrows(ValidationException.class, () -> service.searchBooks(SearchField.TITLE, ""));
        assertThrows(ValidationException.class, () -> service.searchBooks(SearchField.TITLE, "   "));
        assertThrows(ValidationException.class, () -> service.searchBooks(SearchField.TITLE, null));
    }

    // ---------- сортировка ----------

    @Test
    void sortByTitleIgnoresCase() {
        service.addBook(book("вишня", "А", 2000, "Ж"));
        service.addBook(book("Арбуз", "Б", 2000, "Ж"));
        service.addBook(book("банан", "В", 2000, "Ж"));

        List<String> titles = service.getSortedBooks(SortField.TITLE).stream().map(Book::getTitle).toList();

        assertEquals(List.of("Арбуз", "банан", "вишня"), titles);
    }

    @Test
    void sortByAuthorIgnoresCase() {
        service.addBook(book("1", "яблонский", 2000, "Ж"));
        service.addBook(book("2", "Александров", 2000, "Ж"));
        service.addBook(book("3", "Борисов", 2000, "Ж"));

        List<String> authors = service.getSortedBooks(SortField.AUTHOR).stream().map(Book::getAuthor).toList();

        assertEquals(List.of("Александров", "Борисов", "яблонский"), authors);
    }

    @Test
    void sortByYearIsNumeric() {
        service.addBook(book("Поздняя", "А", 2005, "Ж"));
        service.addBook(book("Древняя", "Б", 987, "Ж"));
        service.addBook(book("Средняя", "В", 1999, "Ж"));

        List<Integer> years = service.getSortedBooks(SortField.YEAR).stream()
                .map(Book::getPublicationYear).toList();

        assertEquals(List.of(987, 1999, 2005), years);
    }

    @Test
    void sortKeepsInsertionOrderForEqualValues() {
        service.addBook(book("А", "Один", 2000, "Ж")); // id 1
        service.addBook(book("Б", "Один", 2000, "Ж")); // id 2
        service.addBook(book("В", "Два", 2000, "Ж"));  // id 3

        assertEquals(List.of(3, 1, 2), ids(service.getSortedBooks(SortField.AUTHOR)));
        assertEquals(List.of(1, 2, 3), ids(service.getSortedBooks(SortField.YEAR)));
    }

    @Test
    void sortingDoesNotChangeStorageOrder() {
        service.addBook(book("В", "Я", 2003, "Ж"));
        service.addBook(book("А", "Б", 2001, "Ж"));
        service.addBook(book("Б", "А", 2002, "Ж"));

        service.getSortedBooks(SortField.TITLE);
        service.getSortedBooks(SortField.YEAR);

        assertEquals(List.of(1, 2, 3), ids(repository.findAll()));
    }
}