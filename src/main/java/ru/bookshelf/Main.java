package ru.bookshelf;

import org.flywaydb.core.Flyway;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import ru.bookshelf.config.DatabaseConfig;
import ru.bookshelf.repository.BookRepository;
import ru.bookshelf.repository.JdbcBookRepository;
import ru.bookshelf.service.BookService;
import ru.bookshelf.service.BookValidator;

/**
 * Главный класс приложения BookShelf.
 *
 * Запускает Spring Boot, настраивает репозиторий
 * и бизнес-логику приложения.
 */
@SpringBootApplication
public class Main {

    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    @Bean
    public BookRepository bookRepository() {

        String url = DatabaseConfig.getUrl();
        String user = DatabaseConfig.getUser();
        String password = DatabaseConfig.getPassword();

        Flyway.configure()
                .dataSource(url, user, password)
                .locations("classpath:db/migration")
                .load()
                .migrate();

        return new JdbcBookRepository(url, user, password);
    }

    @Bean
    public BookService bookService(BookRepository repository) {
        return new BookService(
                repository,
                new BookValidator()
        );
    }
}
