package ru.bookshelf.repository;

import ru.bookshelf.exception.BookNotFoundException;
import ru.bookshelf.exception.DatabaseException;
import ru.bookshelf.model.Book;
import ru.bookshelf.model.ReadingStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcBookRepository implements BookRepository {

    private final String url;
    private final String user;
    private final String password;

    public JdbcBookRepository(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    @Override
    public Book save(Book book) {
        String sql = """
                INSERT INTO books
                    (title, author, publication_year, genre, reading_status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            setBookParameters(statement, book);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException(
                            "PostgreSQL не вернул ID добавленной книги"
                    );
                }

                book.setId(keys.getInt(1));
            }

            return book;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Не удалось сохранить книгу в базе данных", e
            );
        }
    }

    @Override
    public Book getById(int id) {
        String sql = """
                SELECT id, title, author, publication_year,
                       genre, reading_status
                FROM books
                WHERE id = ?
                """;

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new BookNotFoundException(id);
                }

                return mapRow(resultSet);
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Не удалось получить книгу из базы данных", e
            );
        }
    }

    @Override
    public List<Book> findAll() {
        String sql = """
                SELECT id, title, author, publication_year,
                       genre, reading_status
                FROM books
                ORDER BY id ASC
                """;

        List<Book> books = new ArrayList<>();

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                books.add(mapRow(resultSet));
            }

            return books;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Не удалось получить список книг из базы данных", e
            );
        }
    }

    @Override
    public void update(Book book) {
        String sql = """
                UPDATE books
                SET title = ?,
                    author = ?,
                    publication_year = ?,
                    genre = ?,
                    reading_status = ?
                WHERE id = ?
                """;

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            setBookParameters(statement, book);
            statement.setInt(6, book.getId());

            int updatedRows = statement.executeUpdate();

            if (updatedRows == 0) {
                throw new BookNotFoundException(book.getId());
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Не удалось обновить книгу в базе данных", e
            );
        }
    }

    @Override
    public void deleteById(int id) {
        String sql = "DELETE FROM books WHERE id = ?";

        try (Connection connection = connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            int deletedRows = statement.executeUpdate();

            if (deletedRows == 0) {
                throw new BookNotFoundException(id);
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Не удалось удалить книгу из базы данных", e
            );
        }
    }

    private void setBookParameters(
            PreparedStatement statement,
            Book book
    ) throws SQLException {

        statement.setString(1, book.getTitle());
        statement.setString(2, book.getAuthor());
        statement.setInt(3, book.getPublicationYear());
        statement.setString(4, book.getGenre());

        // В БД сохраняем имя enum-константы.
        statement.setString(5, book.getReadingStatus().name());
    }

    private Book mapRow(ResultSet resultSet) throws SQLException {
        Book book = new Book(
                resultSet.getString("title"),
                resultSet.getString("author"),
                resultSet.getInt("publication_year"),
                resultSet.getString("genre"),
                ReadingStatus.valueOf(
                        resultSet.getString("reading_status")
                )
        );

        book.setId(resultSet.getInt("id"));

        return book;
    }
}