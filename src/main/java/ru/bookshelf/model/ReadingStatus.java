package ru.bookshelf.model;

/**
 * Статус прочтения книги. toString() возвращает русское название,
 * поэтому значение можно печатать в консоль напрямую.
 */
public enum ReadingStatus {
    UNREAD("Не прочитана"),
    READING("Читаю"),
    READ("Прочитана");

    private final String title;

    ReadingStatus(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return title;
    }
}