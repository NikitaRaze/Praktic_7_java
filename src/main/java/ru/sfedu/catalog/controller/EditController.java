package ru.sfedu.catalog.controller;

import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ru.sfedu.catalog.model.*;
import ru.sfedu.catalog.viewmodel.*;
import java.util.List;
import java.util.function.Consumer;

public class EditController {
    @FXML private Label heading, labelOne, labelTwo, yearLabel, hint;
    @FXML private TextField one, two, year;
    @FXML private VBox authorBox;
    @FXML private ComboBox<Author> writer;
    @FXML private Button save, cancel;
    @FXML private ProgressIndicator progress;
    private Runnable action;

    public void book(Book item, List<Author> names, Consumer<Book> accept) {
        BookForm form = new BookForm();
        heading.setText(item == null ? "Новая книга" : "Изменить книгу");
        labelOne.setText("Название книги");
        labelTwo.setText("ISBN");
        yearLabel.setText("Год издания");
        two.setPromptText("ISBN-10 или ISBN-13");
        writer.getItems().setAll(names);
        one.textProperty().bindBidirectional(form.title);
        two.textProperty().bindBidirectional(form.isbn);
        year.textProperty().bindBidirectional(form.year);
        writer.valueProperty().bindBidirectional(form.author);
        if (item != null) {
            form.title.set(item.title());
            form.isbn.set(item.isbn());
            form.year.set(Integer.toString(item.year()));
            form.author.set(item.author());
        }
        hint.textProperty().bind(form.error);
        save.disableProperty().bind(form.valid.not().or(progress.visibleProperty()));
        action = () -> accept.accept(form.value(item == null ? 0 : item.id()));
    }

    public void author(Author item, Consumer<Author> accept) {
        AuthorForm form = new AuthorForm();
        heading.setText(item == null ? "Новый автор" : "Изменить автора");
        authorBox.setVisible(false);
        authorBox.setManaged(false);
        labelOne.setText("Имя");
        labelTwo.setText("Фамилия");
        yearLabel.setText("Год рождения");
        one.textProperty().bindBidirectional(form.first);
        two.textProperty().bindBidirectional(form.last);
        year.textProperty().bindBidirectional(form.year);
        if (item != null) {
            form.first.set(item.firstName());
            form.last.set(item.lastName());
            form.year.set(Integer.toString(item.birthYear()));
        }
        hint.textProperty().bind(form.error);
        save.disableProperty().bind(form.valid.not().or(progress.visibleProperty()));
        action = () -> accept.accept(form.value(item == null ? 0 : item.id()));
    }

    public void watch(ReadOnlyBooleanProperty busy) {
        progress.visibleProperty().bind(busy);
        cancel.disableProperty().bind(busy);
        one.disableProperty().bind(busy);
        two.disableProperty().bind(busy);
        year.disableProperty().bind(busy);
        writer.disableProperty().bind(busy);
    }

    @FXML private void submit() { action.run(); }
    @FXML private void close() { ((Stage) save.getScene().getWindow()).close(); }
}
