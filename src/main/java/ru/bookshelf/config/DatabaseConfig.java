package ru.bookshelf.config;

/**
 * Настройки подключения к PostgreSQL.
 */
public final class DatabaseConfig {

    private static final String DEFAULT_URL =
            "jdbc:postgresql://localhost:5432/bookshelf";

    private static final String DEFAULT_USER = "bookshelf";

    private DatabaseConfig() {
    }

    public static String getUrl() {
        return getEnvOrDefault("DB_URL", DEFAULT_URL);
    }

    public static String getUser() {
        return getEnvOrDefault("DB_USER", DEFAULT_USER);
    }

    public static String getPassword() {
        String password = System.getenv("DB_PASSWORD");

        if (password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "Не задана переменная окружения DB_PASSWORD. " +
                            "Укажите её в Run | Edit Configurations."
            );
        }

        return password;
    }

    private static String getEnvOrDefault(
            String name,
            String defaultValue
    ) {
        String value = System.getenv(name);

        return value == null || value.isBlank()
                ? defaultValue
                : value;
    }
}