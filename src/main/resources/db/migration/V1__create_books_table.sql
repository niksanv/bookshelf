CREATE TABLE books
(
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    title TEXT NOT NULL CHECK (BTRIM(title) <> ''),

    author TEXT NOT NULL CHECK (BTRIM(author) <> ''),

    publication_year INTEGER NOT NULL
        CHECK (publication_year >= 1),

    genre TEXT NOT NULL CHECK (BTRIM(genre) <> ''),

    reading_status VARCHAR(20) NOT NULL
        CHECK (reading_status IN ('UNREAD', 'READING', 'READ'))
);