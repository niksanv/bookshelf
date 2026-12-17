package ru.bookshelf;

import org.flywaydb.core.Flyway;
import ru.bookshelf.config.DatabaseConfig;
import ru.bookshelf.repository.BookRepository;
import ru.bookshelf.repository.JdbcBookRepository;
import ru.bookshelf.service.BookService;
import ru.bookshelf.service.BookValidator;
import ru.bookshelf.ui.ConsoleMenu;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        System.setOut(
                new PrintStream(
                        System.out,
                        true,
                        StandardCharsets.UTF_8
                )
        );

        String url;
        String user;
        String password;

        // Настраиваем подключение и применяем миграции.
        try {
            url = DatabaseConfig.getUrl();
            user = DatabaseConfig.getUser();
            password = DatabaseConfig.getPassword();

            Flyway.configure()
                    .dataSource(url, user, password)
                    .locations("classpath:db/migration")
                    .load()
                    .migrate();

        } catch (RuntimeException e) {

            System.err.println(
                    "Не удалось подготовить базу данных и запустить BookShelf."
            );

            System.err.println("Причина: " + e.getMessage());

            if (e.getCause() != null
                    && e.getCause().getMessage() != null) {

                System.err.println(
                        "Технические детали: "
                                + e.getCause().getMessage()
                );
            }

            System.err.println(
                    "Проверьте Docker-контейнер PostgreSQL " +
                            "и настройки DB_URL, DB_USER, DB_PASSWORD."
            );

            return;
        }

        // Подключаем PostgreSQL вместо InMemory.
        BookRepository repository =
                new JdbcBookRepository(url, user, password);

        BookService service = new BookService(
                repository,
                new BookValidator()
        );

        try (Scanner scanner =
                     new Scanner(System.in, StandardCharsets.UTF_8)) {

            new ConsoleMenu(service, scanner).run();
        }
    }
}