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

            // Временная проверка подключения напрямую через JDBC
            System.out.println("Проверяем прямое JDBC-подключение...");

            try (Connection connection =
                         DriverManager.getConnection(url, user, password)) {

                System.out.println("JDBC: подключение успешно!");

            } catch (SQLException e) {

                System.err.println("JDBC: подключение НЕ удалось!");
                System.err.println("SQL State: " + e.getSQLState());
                System.err.println("Error: " + e.getMessage());

                return;
            }

            System.out.println("Проверка настроек подключения:");
            System.out.println("DB_URL: " + url);
            System.out.println("DB_USER: " + user);
            System.out.println("DB_PASSWORD задан: "
                    + (password != null && !password.isBlank()));

            System.out.println("DB_PASSWORD совпадает с local_dev_password: "
                    + password.equals("local_dev_password"));

            System.out.println("Длина DB_PASSWORD: " + password.length());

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