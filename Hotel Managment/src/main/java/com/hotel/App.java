package com.hotel;

import com.hotel.db.DatabaseManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        DatabaseManager.initialize();

        FXMLLoader loader = new FXMLLoader(
            App.class.getResource("/com/hotel/main.fxml")
        );
        Parent root = loader.load();
        Scene scene = new Scene(root, 820, 620);
        stage.setTitle("Hotel System");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}