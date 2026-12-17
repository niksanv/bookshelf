# BookShelf

Консольный менеджер личной библиотеки на Java 17. Данные хранятся в PostgreSQL.
PostgreSQL запускается в Docker, изменения схемы базы данных применяются Flyway.

## Возможности

- добавление, просмотр, редактирование и удаление книг;
- поиск по названию, автору и жанру (частичное совпадение, без учёта регистра);
- сортировка по названию, автору и году публикации;
- статус прочтения книги;
- проверка пользовательского ввода и понятные сообщения об ошибках.

## Технологии

- Java 17;
- Maven;
- PostgreSQL 17;
- Docker Compose;
- JDBC;
- Flyway.

## Первый запуск

1. Установите JDK 17+ и Maven 3.8+.
2. Установите и запустите Docker Desktop.
3. В корне проекта скопируйте `.env.example` в `.env` (или используйте уже имеющийся локальный `.env`).
4. При необходимости измените пароль в `.env`. Для локального запуска в IntelliJ IDEA значение `DB_PASSWORD` должно совпадать с `POSTGRES_PASSWORD`.
5. Запустите PostgreSQL:

   ```bash
   docker compose up -d
   ```

6. В IntelliJ IDEA откройте **Run - Edit Configurations**, выберите конфигурацию `ru.bookshelf.Main` и добавьте переменные окружения:

   ```text
   DB_URL=jdbc:postgresql://localhost:5432/bookshelf
   DB_USER=bookshelf
   DB_PASSWORD=local_dev_password
   ```

   Если поменяли пароль в `.env`, укажите здесь тот же пароль. Если порт на компьютере отличается от `5432`, исправьте его и в `DB_URL`.

7. Запустите `ru.bookshelf.Main`. Перед открытием меню Flyway автоматически применит все новые миграции из `src/main/resources/db/migration`.

## Запуск из терминала

```bash
docker compose up -d
mvn clean package
```

Для запуска из IntelliJ IDEA используйте конфигурацию `ru.bookshelf.Main` с переменными окружения из предыдущего раздела.

## Миграции

SQL-миграции находятся в `src/main/resources/db/migration`. Имена имеют формат `Vномер__описание.sql`, например:

- `V1__create_books_table.sql` — создание таблицы книг.


## Проверка базы данных

Открыть консоль PostgreSQL внутри контейнера:

```bash
docker compose exec db psql -U bookshelf -d bookshelf
```

Посмотреть таблицы и данные:

```sql
\dt
SELECT * FROM books ORDER BY id;
SELECT * FROM flyway_schema_history ORDER BY installed_rank;
```

Выйти из `psql`:

```sql
\q
```

## Тесты

```bash
mvn clean test
```


## Docker-команды

```bash
docker compose up -d       # запустить PostgreSQL
docker compose ps          # проверить состояние
docker compose logs -f db  # посмотреть логи
docker compose stop        # остановить контейнер
docker compose start       # запустить остановленный контейнер
docker compose down        # удалить контейнер, сохранив данные в Volume
```
