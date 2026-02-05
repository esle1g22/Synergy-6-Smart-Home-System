package app;

import app.core.Navigator;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception{
        Navigator.init(stage);
        stage.setTitle("Synergy-6");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}


//Test

