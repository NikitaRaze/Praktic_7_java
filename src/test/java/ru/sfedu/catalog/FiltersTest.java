package ru.sfedu.catalog;

import org.junit.jupiter.api.Test;
import ru.sfedu.catalog.model.*;
import ru.sfedu.catalog.util.Filters;
import javafx.collections.*;
import javafx.collections.transformation.FilteredList;
import static org.junit.jupiter.api.Assertions.*;

class FiltersTest {
    private final Author one = new Author(1, "Фёдор", "Достоевский", 1821);
    private final Author two = new Author(2, "Лев", "Толстой", 1828);
    private final Book book = new Book(1, "Идиот", "9785007001113", 2021, one);

    @Test void emptyFilter() {
        assertTrue(Filters.books("   ", null).test(book));
    }

    @Test void combinedFilter() {
        assertTrue(Filters.books(" диО ", one).test(book));
        assertFalse(Filters.books("дио", two).test(book));
        assertFalse(Filters.books("мир", one).test(book));
    }

    @Test void keepsLinkById() {
        Author renamed = new Author(1, "Ф.", "Достоевский", 1821);
        assertTrue(Filters.books("", renamed).test(book));
        assertTrue(Filters.authors("ФЕДОР").test(one));
    }

    @Test void liveList() {
        ObservableList<Book> all = FXCollections.observableArrayList();
        var rows = new FilteredList<>(all, Filters.books("ид", null));
        all.add(book);
        assertEquals(1, rows.size());
        rows.setPredicate(Filters.books("мир", null));
        assertTrue(rows.isEmpty());
        assertEquals(1, all.size());
    }
}
