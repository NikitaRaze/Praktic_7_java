package ru.sfedu.catalog.viewmodel;

import javafx.beans.binding.*;
import javafx.beans.property.*;
import ru.sfedu.catalog.model.*;
import ru.sfedu.catalog.util.Validator;

public class BookForm {
    public final StringProperty title = new SimpleStringProperty("");
    public final StringProperty isbn = new SimpleStringProperty("");
    public final StringProperty year = new SimpleStringProperty("");
    public final ObjectProperty<Author> author = new SimpleObjectProperty<>();
    public final StringBinding error = Bindings.createStringBinding(() ->
            Validator.book(title.get(), isbn.get(), year.get(), author.get()),
            title, isbn, year, author);
    public final BooleanBinding valid = error.isEmpty();

    public Book value(long id) {
        return new Book(id, title.get().strip(), Validator.isbn(isbn.get()),
                Integer.parseInt(year.get()), author.get());
    }
}
