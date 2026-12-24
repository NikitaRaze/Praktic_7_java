package ru.sfedu.catalog.service;

import org.slf4j.*;
import ru.sfedu.catalog.dao.*;
import ru.sfedu.catalog.model.*;
import ru.sfedu.catalog.util.Validator;
import java.sql.*;
import java.io.IOException;

public class CatalogService {
    private static final Logger log = LoggerFactory.getLogger(CatalogService.class);
    private final BookDao books = new BookDao();
    private final AuthorDao authors = new AuthorDao();

    public Catalog load() {
        return run("Загрузка каталога", null);
    }

    public Catalog save(Book book) {
        check(Validator.book(book.title(), book.isbn(), "" + book.year(), book.author()));
        return run(book.id() == 0 ? "Добавление книги" : "Изменение книги",
                db -> books.save(db, book));
    }

    public Catalog save(Author author) {
        check(Validator.author(author.firstName(), author.lastName(), "" + author.birthYear()));
        return run(author.id() == 0 ? "Добавление автора" : "Изменение автора",
                db -> authors.save(db, author));
    }

    public Catalog delete(Book book) {
        return run("Удаление книги", db -> books.delete(db, book.id()));
    }

    public Catalog delete(Author author) {
        return run("Удаление автора", db -> authors.delete(db, author.id()));
    }

    private interface Change {
        int apply(Connection db) throws SQLException;
    }

    // Запись и повторное чтение проходят в одной транзакции.
    private Catalog run(String action, Change change) {
        try (var db = Database.open()) {
            db.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            db.setAutoCommit(false);
            try {
                if (change != null && change.apply(db) != 1)
                    throw new IllegalStateException("Запись не найдена. Обновите каталог.");
                var names = authors.all(db);
                var items = books.all(db, names);
                for (Book b : items) {
                    if (b.year() < b.author().birthYear())
                        throw new IllegalStateException("Автор родился позже издания «"
                                + b.title() + "». Проверьте год рождения.");
                }
                db.commit();
                log.info("{}: книг {}, авторов {}", action, items.size(), names.size());
                return new Catalog(items, names);
            } catch (SQLException | RuntimeException e) {
                try { db.rollback(); } catch (SQLException ex) { e.addSuppressed(ex); }
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException(explain(e), e);
        } catch (IOException e) {
            throw new IllegalStateException("Проверьте db.properties в папке проекта.", e);
        }
    }

    private String explain(SQLException e) {
        return switch (String.valueOf(e.getSQLState())) {
            case "23505" -> e.getMessage().contains("books_isbn_key")
                    ? "Книга с таким ISBN уже есть в каталоге. Введите другой ISBN."
                    : "Автор с такими именем, фамилией и годом рождения уже есть.";
            case "23503" -> "Проверьте связь с автором. Сначала перенесите его книги к другому автору.";
            case "28P01", "28000" -> "Проверьте имя пользователя и пароль PostgreSQL.";
            case "42P01", "3F000" -> "Создайте таблицы каталога по инструкции в README.";
            case "08001", "08006", "3D000" -> "Проверьте адрес базы и запуск PostgreSQL.";
            default -> "Ошибка PostgreSQL (" + e.getSQLState() + "). Подробности в logs/catalog.log.";
        };
    }

    private void check(String error) {
        if (!error.isEmpty()) throw new IllegalArgumentException(error);
    }
}
