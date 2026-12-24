package ru.sfedu.catalog.dao;

import ru.sfedu.catalog.model.Author;
import java.sql.*;
import java.util.*;

public class AuthorDao {
    public List<Author> all(Connection db) throws SQLException {
        List<Author> rows = new ArrayList<>();
        String sql = "SELECT * FROM catalog7.authors ORDER BY last_name, first_name, id";
        try (var stmt = db.prepareStatement(sql); var rs = stmt.executeQuery()) {
            while (rs.next()) rows.add(new Author(rs.getLong("id"),
                    rs.getString("first_name"), rs.getString("last_name"),
                    rs.getInt("birth_year")));
        }
        return rows;
    }

    public int save(Connection db, Author a) throws SQLException {
        String sql = a.id() == 0
                ? "INSERT INTO catalog7.authors(first_name,last_name,birth_year) VALUES (?,?,?)"
                : "UPDATE catalog7.authors SET first_name=?,last_name=?,birth_year=? WHERE id=?";
        try (var stmt = db.prepareStatement(sql)) {
            stmt.setString(1, a.firstName());
            stmt.setString(2, a.lastName());
            stmt.setInt(3, a.birthYear());
            if (a.id() != 0) stmt.setLong(4, a.id());
            return stmt.executeUpdate();
        }
    }

    public int delete(Connection db, long id) throws SQLException {
        try (var stmt = db.prepareStatement("DELETE FROM catalog7.authors WHERE id=?")) {
            stmt.setLong(1, id);
            return stmt.executeUpdate();
        }
    }
}
