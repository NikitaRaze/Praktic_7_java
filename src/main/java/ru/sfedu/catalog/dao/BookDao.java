package ru.sfedu.catalog.dao;

import ru.sfedu.catalog.model.*;
import java.sql.*;
import java.util.*;

public class BookDao {
    public List<Book> all(Connection db, List<Author> authors) throws SQLException {
        Map<Long, Author> byId = new HashMap<>();
        for (Author a : authors) byId.put(a.id(), a);
        List<Book> rows = new ArrayList<>();
        try (var stmt = db.prepareStatement("SELECT * FROM catalog7.books ORDER BY title,id");
             var rs = stmt.executeQuery()) {
            while (rs.next()) rows.add(new Book(rs.getLong("id"), rs.getString("title"),
                    rs.getString("isbn"), rs.getInt("publication_year"),
                    byId.get(rs.getLong("author_id"))));
        }
        return rows;
    }

    public int save(Connection db, Book b) throws SQLException {
        String sql = b.id() == 0
                ? "INSERT INTO catalog7.books(title,isbn,publication_year,author_id) VALUES (?,?,?,?)"
                : "UPDATE catalog7.books SET title=?,isbn=?,publication_year=?,author_id=? WHERE id=?";
        try (var stmt = db.prepareStatement(sql)) {
            stmt.setString(1, b.title());
            stmt.setString(2, b.isbn());
            stmt.setInt(3, b.year());
            stmt.setLong(4, b.author().id());
            if (b.id() != 0) stmt.setLong(5, b.id());
            return stmt.executeUpdate();
        }
    }

    public int delete(Connection db, long id) throws SQLException {
        try (var stmt = db.prepareStatement("DELETE FROM catalog7.books WHERE id=?")) {
            stmt.setLong(1, id);
            return stmt.executeUpdate();
        }
    }
}
