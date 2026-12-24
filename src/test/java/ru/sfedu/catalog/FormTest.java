package ru.sfedu.catalog;

import org.junit.jupiter.api.Test;
import ru.sfedu.catalog.model.Author;
import ru.sfedu.catalog.viewmodel.*;
import static org.junit.jupiter.api.Assertions.*;

class FormTest {
    @Test void bookReactsToEachChange() {
        BookForm form = new BookForm();
        assertFalse(form.valid.get());
        form.title.set("  Идиот ");
        form.year.set("2020");
        form.isbn.set("978-5-0070-0111-3");
        assertFalse(form.valid.get());
        form.author.set(new Author(1, "Фёдор", "Достоевский", 1821));
        assertTrue(form.valid.get());
        assertEquals("Идиот", form.value(5).title());
        assertEquals("9785007001113", form.value(5).isbn());
        form.year.set("ошибка");
        assertFalse(form.valid.get());
        assertFalse(form.error.get().isEmpty());
    }

    @Test void authorReactsToEachChange() {
        AuthorForm form = new AuthorForm();
        form.first.set("Лев");
        form.last.set("Толстой");
        assertFalse(form.valid.get());
        form.year.set("1828");
        assertTrue(form.valid.get());
        assertEquals(1828, form.value(1).birthYear());
        form.last.set("");
        assertFalse(form.valid.get());
    }
}
