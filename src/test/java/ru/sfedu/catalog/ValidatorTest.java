package ru.sfedu.catalog;

import org.junit.jupiter.api.Test;
import ru.sfedu.catalog.model.Author;
import ru.sfedu.catalog.util.Validator;
import java.time.Year;
import static org.junit.jupiter.api.Assertions.*;

class ValidatorTest {
    private final Author author = new Author(1, "Лев", "Толстой", 1828);
    private final String isbn = "9785007001120";

    @Test void validBook() {
        assertEquals("", Validator.book("Война и мир", isbn, "2019", author));
    }

    @Test void requiredFields() {
        assertFalse(Validator.book(" ", isbn, "2019", author).isEmpty());
        assertFalse(Validator.book("Книга", isbn, "2019", null).isEmpty());
        assertFalse(Validator.author("", "Толстой", "1828").isEmpty());
        assertFalse(Validator.author("Лев", " ", "1828").isEmpty());
    }

    @Test void years() {
        int now = Year.now().getValue();
        assertTrue(Validator.year("1000"));
        assertTrue(Validator.year("" + now));
        for (String value : new String[]{"", "год", "0999", "-1", "193.0", "" + (now + 1)}) {
            assertFalse(Validator.author("Лев", "Толстой", value).isEmpty());
            assertFalse(Validator.book("Книга", isbn, value, author).isEmpty());
        }
    }

    @Test void publicationBeforeBirth() {
        assertFalse(Validator.book("Книга", isbn, "1800", author).isEmpty());
    }

    @Test void acceptedIsbnFormats() {
        assertTrue(Validator.validIsbn("978-5-0070-0112-0"));
        assertTrue(Validator.validIsbn("0-8044-2957-x"));
        assertTrue(Validator.validIsbn("0 306 40615 2"));
        assertEquals(isbn, Validator.isbn("978-5-0070-0112-0"));
    }

    @Test void wrongIsbn() {
        for (String code : new String[]{"", "123", "9785007001125", "0804429571", "abcdefghij"})
            assertFalse(Validator.validIsbn(code));
    }
}
