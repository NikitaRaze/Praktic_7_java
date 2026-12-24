package ru.sfedu.catalog.dao;

import org.postgresql.ds.PGSimpleDataSource;
import java.io.*;
import java.nio.file.*;
import java.sql.*;
import java.util.Properties;

public final class Database {
    private Database() {}

    public static Connection open() throws IOException, SQLException {
        var config = new Properties();
        Path file = Path.of("db.properties");
        String exe = System.getProperty("jpackage.app-path");
        if (exe != null) {
            // В Windows образ находится в папке Catalog рядом с db.properties.
            file = Path.of(exe).getParent().getParent().resolve("db.properties");
        }
        if (Files.exists(file)) {
            try (var reader = Files.newBufferedReader(file)) {
                config.load(reader);
            }
        }
        var db = new PGSimpleDataSource();
        db.setURL(setting(config, "DB_URL", "db.url"));
        db.setUser(setting(config, "DB_USER", "db.user"));
        db.setPassword(setting(config, "DB_PASSWORD", "db.password"));
        db.setConnectTimeout(5);
        db.setSocketTimeout(15);
        return db.getConnection();
    }

    private static String setting(Properties props, String var, String key) throws IOException {
        String value = System.getenv().getOrDefault(var, props.getProperty(key));
        if (value == null || value.isBlank())
            throw new IOException("Отсутствует параметр " + key);
        return value;
    }
}
