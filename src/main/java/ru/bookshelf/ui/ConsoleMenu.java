package ru.bookshelf.ui;

import ru.bookshelf.exception.BookNotFoundException;
import ru.bookshelf.exception.ValidationException;
import ru.bookshelf.model.Book;
import ru.bookshelf.model.ReadingStatus;
import ru.bookshelf.model.SearchField;
import ru.bookshelf.model.SortField;
import ru.bookshelf.service.BookService;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Консольный интерфейс: показывает меню, читает ввод, вызывает сервис и печатает результат.
 * Правил проверки данных и работы с хранилищем здесь нет.
 */
public class ConsoleMenu {

    private final BookService service;
    private final Scanner scanner;

    public ConsoleMenu(BookService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
    }

    public void run() {
        System.out.println("=== BookShelf: личная библиотека ===");
        try {
            boolean running = true;
            while (running) {
                printMenu();
                String choice = readLine("Выберите пункт: ");
                try {
                    switch (choice) {
                        case "1" -> addBook();
                        case "2" -> showAllBooks();
                        case "3" -> searchBooks();
                        case "4" -> editBook();
                        case "5" -> deleteBook();
                        case "6" -> sortBooks();
                        case "7" -> running = false;
                        default -> System.out.println("Ошибка: нет такого пункта. Введите число от 1 до 7.");
                    }
                } catch (ValidationException | BookNotFoundException e) {
                    // любая ошибка операции: показываем сообщение и возвращаемся в меню
                    System.out.println("Ошибка: " + e.getMessage());
                }
            }
            System.out.println("До свидания!");
        } catch (NoSuchElementException e) {
            // ввод закончился (Ctrl+D / Ctrl+Z): завершаем без аварийного сообщения
            System.out.println();
            System.out.println("Ввод завершён. До свидания!");
        }
    }

    // ---------- пункты меню ----------

    private void printMenu() {
        System.out.println();
        System.out.println("Главное меню:");
        System.out.println("  1. Добавить книгу");
        System.out.println("  2. Показать все книги");
        System.out.println("  3. Найти книгу");
        System.out.println("  4. Редактировать книгу");
        System.out.println("  5. Удалить книгу");
        System.out.println("  6. Отсортировать книги");
        System.out.println("  7. Выход");
    }

    private void addBook() {
        System.out.println("--- Добавление книги ---");
        String title = readLine("Название: ");
        String author = readLine("Автор: ");
        int year = readInt("Год публикации: ", null);
        String genre = readLine("Жанр: ");
        ReadingStatus status = readChoice("Статус прочтения:", ReadingStatus.values(), ReadingStatus.UNREAD);

        Book added = service.addBook(new Book(title, author, year, genre, status));
        System.out.println("Книга добавлена:");
        printBook(added);
    }

    private void showAllBooks() {
        showBooks(service.getAllBooks(), "Каталог пуст. Добавьте первую книгу (пункт 1).");
    }

    private void searchBooks() {
        System.out.println("--- Поиск книги ---");
        SearchField field = readChoice("Где искать:", SearchField.values(), null);
        String query = readLine("Что искать (часть слова, регистр не важен): ");

        showBooks(service.searchBooks(field, query), "Ничего не найдено.");
    }

    private void editBook() {
        System.out.println("--- Редактирование книги ---");
        int id = readInt("ID книги (список с ID: пункт 2): ", null);
        Book current = service.getBookById(id);

        System.out.println("Текущие данные:");
        printBook(current);
        System.out.println("Введите новые значения. Пустая строка: оставить без изменений.");

        String title = readOrKeep("Название", current.getTitle());
        String author = readOrKeep("Автор", current.getAuthor());
        int year = readInt("Год публикации [" + current.getPublicationYear() + "]: ", current.getPublicationYear());
        String genre = readOrKeep("Жанр", current.getGenre());
        ReadingStatus status = readChoice("Статус прочтения:", ReadingStatus.values(), current.getReadingStatus());

        Book updated = service.updateBook(id, new Book(title, author, year, genre, status));
        System.out.println("Книга обновлена:");
        printBook(updated);
    }

    private void deleteBook() {
        System.out.println("--- Удаление книги ---");
        int id = readInt("ID книги (список с ID: пункт 2): ", null);
        Book book = service.getBookById(id);

        System.out.println("Будет удалена книга:");
        printBook(book);
        if (confirm("Удалить эту книгу?")) {
            service.deleteBook(id);
            System.out.println("Книга удалена.");
        } else {
            System.out.println("Удаление отменено.");
        }
    }

    private void sortBooks() {
        System.out.println("--- Сортировка книг ---");
        SortField field = readChoice("Сортировать:", SortField.values(), null);

        showBooks(service.getSortedBooks(field), "Каталог пуст, сортировать нечего.");
    }

    // ---------- вывод ----------

    /** Одна книга подробно. */
    private void printBook(Book book) {
        System.out.println("  ID:              " + book.getId());
        System.out.println("  Название:        " + book.getTitle());
        System.out.println("  Автор:           " + book.getAuthor());
        System.out.println("  Год публикации:  " + book.getPublicationYear());
        System.out.println("  Жанр:            " + book.getGenre());
        System.out.println("  Статус:          " + book.getReadingStatus());
    }

    /** Список книг таблицей; если список пуст, выводит переданное сообщение. */
    private void showBooks(List<Book> books, String emptyMessage) {
        if (books.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }

        // ширина колонок подбирается по самому длинному значению
        int titleWidth = "Название".length();
        int authorWidth = "Автор".length();
        int genreWidth = "Жанр".length();
        for (Book book : books) {
            titleWidth = Math.max(titleWidth, book.getTitle().length());
            authorWidth = Math.max(authorWidth, book.getAuthor().length());
            genreWidth = Math.max(genreWidth, book.getGenre().length());
        }
        String format = "%-4s %-" + titleWidth + "s  %-" + authorWidth + "s  %-6s %-" + genreWidth + "s  %s";

        String header = String.format(format, "ID", "Название", "Автор", "Год", "Жанр", "Статус");
        System.out.println("Книг: " + books.size());
        System.out.println(header);
        System.out.println("-".repeat(header.length()));
        for (Book book : books) {
            System.out.println(String.format(format, book.getId(), book.getTitle(), book.getAuthor(),
                    book.getPublicationYear(), book.getGenre(), book.getReadingStatus()));
        }
    }

    // ---------- ввод ----------

    /** Печатает приглашение и читает строку (пробелы по краям убираются). */
    private String readLine(String prompt) {
        System.out.print(prompt);
        System.out.flush();
        return scanner.nextLine().strip();
    }

    /** Для редактирования: пустой ввод оставляет текущее значение. */
    private String readOrKeep(String fieldName, String current) {
        String text = readLine(fieldName + " [" + current + "]: ");
        return text.isEmpty() ? current : text;
    }

    /**
     * Читает целое число, пока пользователь не введёт его правильно.
     *
     * @param defaultValue значение для пустого ввода; null означает «число обязательно»
     */
    private int readInt(String prompt, Integer defaultValue) {
        while (true) {
            String text = readLine(prompt);
            if (text.isEmpty() && defaultValue != null) {
                return defaultValue;
            }
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: нужно ввести целое число.");
            }
        }
    }

    /**
     * Показывает нумерованный список и возвращает выбранный элемент.
     *
     * @param defaultValue значение для пустого ввода; null означает «выбор обязателен»
     */
    private <T> T readChoice(String title, T[] options, T defaultValue) {
        System.out.println(title);
        for (int i = 0; i < options.length; i++) {
            System.out.println("  " + (i + 1) + ". " + options[i]);
        }
        String prompt = defaultValue == null ? "Ваш выбор: " : "Ваш выбор [Enter: " + defaultValue + "]: ";

        while (true) {
            String text = readLine(prompt);
            if (text.isEmpty() && defaultValue != null) {
                return defaultValue;
            }
            try {
                int number = Integer.parseInt(text);
                if (number >= 1 && number <= options.length) {
                    return options[number - 1];
                }
            } catch (NumberFormatException e) {
                // не число: сообщение об ошибке ниже
            }
            System.out.println("Ошибка: введите номер от 1 до " + options.length + ".");
        }
    }

    /** Спрашивает «да/нет», пока не получит понятный ответ. */
    private boolean confirm(String question) {
        while (true) {
            String answer = readLine(question + " (д/н): ").toLowerCase();
            if (answer.equals("д") || answer.equals("да")) {
                return true;
            }
            if (answer.equals("н") || answer.equals("нет")) {
                return false;
            }
            System.out.println("Ошибка: ответьте «д» или «н».");
        }
    }
}