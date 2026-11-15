package ru.bookshelf;

import ru.bookshelf.repository.BookRepository;
import ru.bookshelf.repository.InMemoryBookRepository;
import ru.bookshelf.service.BookService;
import ru.bookshelf.service.BookValidator;
import ru.bookshelf.ui.ConsoleMenu;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Точка входа: создаёт объекты и связывает их через конструкторы.
 */
public class Main {

    public static void main(String[] args) {
        // русские буквы в консоли: ввод и вывод в UTF-8
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        BookRepository repository = new InMemoryBookRepository();
        BookService service = new BookService(repository, new BookValidator());

        // единственный Scanner на System.in; закрывается автоматически
        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            new ConsoleMenu(service, scanner).run();
        }
    }
}