module app {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;
    requires jdk.compiler;
    requires java.mail;
    requires java.net.http;
    requires com.google.gson;

    exports app;
    exports app.model;

    opens app to javafx.graphics;
    opens app.controller.page to javafx.fxml;
    opens app.controller.component to javafx.fxml;
    opens app.core to javafx.fxml;
    opens app.model to javafx.fxml;
    opens app.util to javafx.fxml;
    opens app.database to javafx.fxml;
}