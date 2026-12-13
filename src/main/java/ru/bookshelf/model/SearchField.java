package ru.bookshelf.model;

/**
 * Поле, по которому ищем книги.
 */
public enum SearchField {
    TITLE("По названию"),
    AUTHOR("По автору"),
    GENRE("По жанру");

    private final String title;

    SearchField(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return title;
    }
}