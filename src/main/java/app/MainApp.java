package app;

import app.core.Navigator;
import app.database.DatabaseInitialize;
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception{
        DatabaseInitialize.initialize();
        Parent root = FXMLLoader.load(getClass().getResource("/fxml/welcomepage.fxml"));
        Navigator.init(stage);
        Navigator.goTo("welcomepage");
        stage.setTitle("Synergy-6");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

