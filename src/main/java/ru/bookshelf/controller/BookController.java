package ru.bookshelf.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import ru.bookshelf.dto.BookRequest;
import ru.bookshelf.model.Book;
import ru.bookshelf.service.BookService;
import ru.bookshelf.model.SearchField;
import ru.bookshelf.model.SortField;

import java.util.List;

/**
 * REST-контроллер для управления книгами.
 */
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public List<Book> getAllBooks() {
        return bookService.getAllBooks();
    }

    @GetMapping("/{id}")
    public Book getBookById(@PathVariable int id) {
        return bookService.getBookById(id);
    }

    @PostMapping
    public ResponseEntity<Book> addBook(
            @RequestBody BookRequest request
    ) {
        Book book = bookService.addBook(request.toBook());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(book);
    }

    @PutMapping("/{id}")
    public Book updateBook(
            @PathVariable int id,
            @RequestBody BookRequest request
    ) {
        return bookService.updateBook(id, request.toBook());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(
            @PathVariable int id
    ) {
        bookService.deleteBook(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public List<Book> searchBooks(
            @RequestParam SearchField field,
            @RequestParam String query
    ) {
        return bookService.searchBooks(field, query);
    }

    @GetMapping("/sort")
    public List<Book> getSortedBooks(
            @RequestParam SortField field
    ) {
        return bookService.getSortedBooks(field);
    }

}
