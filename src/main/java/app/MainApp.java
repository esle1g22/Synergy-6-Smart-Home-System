package app;

import app.core.Navigator;
import app.database.DatabaseInitialize;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        DatabaseInitialize.initialize();
        Navigator.init(stage);
        Navigator.goTo("controlpage");
        stage.setTitle("Synergy-6");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

//hi
//hi