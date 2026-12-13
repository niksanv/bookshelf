package ru.bookshelf.model;

/**
 * Поле, по которому сортируем книги (по возрастанию).
 */
public enum SortField {
    TITLE("По названию"),
    AUTHOR("По автору"),
    YEAR("По году публикации");

    private final String title;

    SortField(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return title;
    }
}