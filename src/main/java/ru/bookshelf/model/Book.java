package ru.bookshelf.model;

/**
 * Книга. Все поля, кроме ID, после создания не меняются.
 * ID присваивает хранилище при сохранении книги.
 */
public class Book {

    private int id;
    private final String title;
    private final String author;
    private final int publicationYear;
    private final String genre;
    private final ReadingStatus readingStatus;

    public Book(String title, String author, int publicationYear, String genre, ReadingStatus readingStatus) {
        this.title = title;
        this.author = author;
        this.publicationYear = publicationYear;
        this.genre = genre;
        this.readingStatus = readingStatus;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    public String getGenre() {
        return genre;
    }

    public ReadingStatus getReadingStatus() {
        return readingStatus;
    }
}