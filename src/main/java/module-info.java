module app {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens app to javafx.graphics;
    opens app.controller to javafx.fxml;
    opens app.core to javafx.fxml;
    opens app.model to javafx.fxml;
    opens app.ui.page to javafx.fxml;
    opens app.util to javafx.fxml;
}