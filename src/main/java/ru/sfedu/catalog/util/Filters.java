package ru.sfedu.catalog.util;

import ru.sfedu.catalog.model.*;
import java.util.Locale;
import java.util.function.Predicate;

public final class Filters {
    private Filters() {}

    public static Predicate<Book> books(String text, Author author) {
        String key = key(text);
        return book -> key(book.title()).contains(key)
                && (author == null || book.author().id() == author.id());
    }

    public static Predicate<Author> authors(String text) {
        String key = key(text);
        return author -> key(author.name()).contains(key);
    }

    private static String key(String text) {
        return text.strip().toLowerCase(Locale.ROOT).replace('ё', 'е');
    }
}
