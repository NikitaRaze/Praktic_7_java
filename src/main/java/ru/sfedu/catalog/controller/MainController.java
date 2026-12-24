package ru.sfedu.catalog.controller;

import javafx.beans.binding.Bindings;
import javafx.beans.property.*;
import javafx.collections.*;
import javafx.collections.transformation.*;
import javafx.concurrent.Task;
import javafx.fxml.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.*;
import org.slf4j.*;
import ru.sfedu.catalog.model.*;
import ru.sfedu.catalog.service.CatalogService;
import ru.sfedu.catalog.util.Filters;
import java.io.IOException;
import java.util.function.Function;
import java.util.function.Supplier;

public class MainController {
    private static final Logger log = LoggerFactory.getLogger(MainController.class);
    private static final Author ALL = new Author(0, "", "Все авторы", 0);
    private final CatalogService service = new CatalogService();
    private final BooleanProperty busy = new SimpleBooleanProperty(false);
    private final ObservableList<Book> items = FXCollections.observableArrayList();
    private final ObservableList<Author> names = FXCollections.observableArrayList();
    private final FilteredList<Book> shown = new FilteredList<>(items);
    private final FilteredList<Author> writers = new FilteredList<>(names);

    @FXML private TableView<Book> books;
    @FXML private TableView<Author> authors;
    @FXML private TableColumn<Book, String> titleCol, isbnCol, byCol;
    @FXML private TableColumn<Book, Integer> yearCol;
    @FXML private TableColumn<Author, String> firstCol, lastCol;
    @FXML private TableColumn<Author, Integer> birthCol;
    @FXML private ToggleButton booksTab, authorsTab;
    @FXML private Button add, edit, delete, refresh;
    @FXML private TextField search;
    @FXML private ComboBox<Author> filter;
    @FXML private Label count, status;
    @FXML private ProgressIndicator progress;

    @FXML private void initialize() {
        column(titleCol, Book::title);
        column(isbnCol, Book::isbn);
        column(yearCol, Book::year);
        column(byCol, book -> book.author().name());
        column(firstCol, Author::firstName);
        column(lastCol, Author::lastName);
        column(birthCol, Author::birthYear);
        connect(books, shown, items);
        connect(authors, writers, names);
        search.textProperty().addListener((obs, old, value) -> applyFilter());
        filter.valueProperty().addListener((obs, old, value) -> applyFilter());
        filter.visibleProperty().bind(books.visibleProperty());
        filter.managedProperty().bind(filter.visibleProperty());
        progress.visibleProperty().bind(busy);
        progress.managedProperty().bind(busy);
        refresh.disableProperty().bind(busy);
        add.disableProperty().bind(busy);
        var empty = Bindings.when(books.visibleProperty())
                .then(books.getSelectionModel().selectedItemProperty().isNull())
                .otherwise(authors.getSelectionModel().selectedItemProperty().isNull());
        edit.disableProperty().bind(empty.or(busy));
        delete.disableProperty().bind(edit.disableProperty());
        count.textProperty().bind(Bindings.createStringBinding(() -> books.isVisible()
                ? "Книги: " + shown.size() + " из " + items.size()
                : "Авторы: " + writers.size() + " из " + names.size(),
                books.visibleProperty(), shown, writers, items, names));
    }

    private <T, V> void column(TableColumn<T, V> col, Function<T, V> read) {
        col.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(read.apply(row.getValue())));
    }

    private <T> void connect(TableView<T> table, FilteredList<T> rows, ObservableList<T> all) {
        SortedList<T> sorted = new SortedList<>(rows);
        sorted.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sorted);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        Label label = new Label();
        label.textProperty().bind(Bindings.createStringBinding(() -> {
            if (busy.get()) return "Загрузка…";
            return all.isEmpty() ? "Пока нет записей" : "Совпадений нет. Попробуйте сбросить фильтр.";
        }, busy, all));
        table.setPlaceholder(label);
    }

    @FXML private void openBooks() { switchTable(true); }
    @FXML private void openAuthors() { switchTable(false); }

    private void switchTable(boolean showBooks) {
        booksTab.setSelected(showBooks);
        authorsTab.setSelected(!showBooks);
        if (books.isVisible() == showBooks) return;
        books.setVisible(showBooks);
        authors.setVisible(!showBooks);
        add.setText(showBooks ? "+  Добавить книгу" : "+  Добавить автора");
        search.setPromptText(showBooks ? "Поиск по названию книги" : "Поиск по имени или фамилии");
        reset();
    }

    @FXML private void reset() {
        search.clear();
        filter.setValue(ALL);
    }

    private void applyFilter() {
        Author selected = filter.getValue();
        shown.setPredicate(Filters.books(search.getText(), selected == ALL ? null : selected));
        writers.setPredicate(Filters.authors(search.getText()));
    }

    @FXML public void reload() { execute("Каталог обновлён", service::load, null); }
    @FXML private void addItem() { dialog(false); }
    @FXML private void editItem() { dialog(true); }

    private void dialog(boolean editing) {
        Stage form = new Stage();
        form.initOwner(books.getScene().getWindow());
        form.initModality(Modality.WINDOW_MODAL);
        form.setTitle("Книжный каталог");
        form.setResizable(false);
        form.setOnCloseRequest(event -> { if (isBusy()) event.consume(); });
        try {
            var loader = new FXMLLoader(getClass().getResource("/edit-dialog.fxml"));
            form.setScene(new Scene(loader.load()));
            EditController controller = loader.getController();
            controller.watch(busy);
            if (books.isVisible()) {
                if (names.isEmpty()) {
                    alert(null, "Сначала добавьте автора на вкладке «Авторы».");
                    return;
                }
                Book book = editing ? books.getSelectionModel().getSelectedItem() : null;
                controller.book(book, names, data ->
                        execute("Книга сохранена", () -> service.save(data), form));
            } else {
                Author author = editing ? authors.getSelectionModel().getSelectedItem() : null;
                controller.author(author, data ->
                        execute("Автор сохранён", () -> service.save(data), form));
            }
            form.showAndWait();
        } catch (IOException e) {
            log.error("Ошибка загрузки формы", e);
            alert(null, "Не удалось открыть форму.");
        }
    }

    @FXML private void deleteItem() {
        boolean isBook = books.isVisible();
        Book book = books.getSelectionModel().getSelectedItem();
        Author author = authors.getSelectionModel().getSelectedItem();
        String name = isBook ? book.title() : author.name();
        var yes = new ButtonType("Удалить", ButtonBar.ButtonData.YES);
        var no = new ButtonType("Отмена", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert dialog = new Alert(Alert.AlertType.CONFIRMATION,
                "Удалить «" + name + "»?", yes, no);
        dialog.initOwner(books.getScene().getWindow());
        ((Button) dialog.getDialogPane().lookupButton(yes)).setDefaultButton(false);
        ((Button) dialog.getDialogPane().lookupButton(no)).setDefaultButton(true);
        dialog.setTitle("Подтверждение");
        dialog.setHeaderText(isBook ? "Удаление книги" : "Удаление автора");
        if (dialog.showAndWait().orElse(no) == yes) {
            execute("Запись удалена", () -> isBook
                    ? service.delete(book) : service.delete(author), null);
        }
    }

    private void execute(String message, Supplier<Catalog> operation, Stage form) {
        busy.set(true);
        status.setText("Обращение к базе данных…");
        Task<Catalog> task = new Task<>() {
            @Override protected Catalog call() { return operation.get(); }
        };
        task.setOnSucceeded(event -> {
            Catalog result = task.getValue();
            Author selected = filter.getValue();
            names.setAll(result.authors());
            items.setAll(result.books());
            filter.getItems().setAll(ALL);
            filter.getItems().addAll(names);
            filter.setValue(selected == null ? ALL : names.stream()
                    .filter(a -> a.id() == selected.id()).findFirst().orElse(ALL));
            applyFilter();
            busy.set(false);
            status.setText(message);
            if (form != null) form.close();
        });
        task.setOnFailed(event -> {
            busy.set(false);
            status.setText("Операция не выполнена");
            Throwable error = task.getException();
            log.error("Ошибка работы с каталогом", error);
            alert(form, error.getMessage());
        });
        Thread thread = new Thread(task, "catalog-db");
        thread.setDaemon(true);
        thread.start();
    }

    private void alert(Stage owner, String text) {
        Alert dialog = new Alert(Alert.AlertType.ERROR);
        dialog.initOwner(owner == null ? books.getScene().getWindow() : owner);
        dialog.setTitle("Книжный каталог");
        dialog.setHeaderText("Операция не выполнена");
        dialog.setContentText(text);
        dialog.showAndWait();
    }

    public boolean isBusy() { return busy.get(); }
}
