package app.controller.page;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.input.MouseEvent;

public class ForgetPasswordController {

    @FXML
    private void openForgetPassword(MouseEvent event) {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/fxml/forgetpassword.fxml")
            );

            Stage stage = new Stage();
            stage.setTitle("Forget Password");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
