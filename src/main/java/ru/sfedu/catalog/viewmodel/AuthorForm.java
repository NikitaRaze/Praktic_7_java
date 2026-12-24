package ru.sfedu.catalog.viewmodel;

import javafx.beans.binding.*;
import javafx.beans.property.*;
import ru.sfedu.catalog.model.Author;
import ru.sfedu.catalog.util.Validator;

public class AuthorForm {
    public final StringProperty first = new SimpleStringProperty("");
    public final StringProperty last = new SimpleStringProperty("");
    public final StringProperty year = new SimpleStringProperty("");
    public final StringBinding error = Bindings.createStringBinding(() ->
            Validator.author(first.get(), last.get(), year.get()), first, last, year);
    public final BooleanBinding valid = error.isEmpty();

    public Author value(long id) {
        return new Author(id, first.get().strip(), last.get().strip(), Integer.parseInt(year.get()));
    }
}
