package app;

import app.core.Navigator;
import app.database.DatabaseManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception{
        DatabaseManager.initialize();
        Navigator.init(stage);
        stage.setTitle("Synergy-6");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}


//Test

