package ru.sfedu.catalog;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ru.sfedu.catalog.controller.MainController;

public class App extends Application {
    @Override public void start(Stage stage) throws Exception {
        var loader = new FXMLLoader(App.class.getResource("/main-view.fxml"));
        Scene scene = new Scene(loader.load());
        MainController controller = loader.getController();
        stage.setTitle("Книжный каталог");
        stage.setMinWidth(930);
        stage.setMinHeight(560);
        stage.setScene(scene);
        stage.setOnCloseRequest(event -> {
            if (controller.isBusy()) event.consume();
        });
        stage.show();
        controller.reload();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
