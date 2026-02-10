package app.controller.component;

import app.database.UserDatabase;
import app.util.EmailSender;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.input.MouseEvent;

import javax.mail.MessagingException;
import java.util.concurrent.ThreadLocalRandom;

public class ForgetPasswordController {

    public String emailKeyIn;
    public String currentOTP;

    @FXML
    private TextField emailField, OTPField, newPasswordField;

    public void sendOTP() {
        String username = UserDatabase.getUsernameByEmail(emailField.getText());
        if (username == null) {
            return;
        }

        String randomOTP = String.format("%06d", ThreadLocalRandom.current().nextInt(0, 1_000_000));
        currentOTP = randomOTP;
        emailKeyIn = emailField.getText();
        System.out.println(randomOTP);

        try {
            EmailSender.sendEmail(emailField.getText(), "Change your password on SYnergy-6", randomOTP);
        } catch (MessagingException ex) {
            throw new RuntimeException(ex);
        }
    }

    public void verifyOTP() {
        if (OTPField.getText().equals(currentOTP) && emailField.getText().equals(emailKeyIn)) {
            UserDatabase.updatePassword(UserDatabase.getUsernameByEmail(emailKeyIn) , newPasswordField.getText());
        }
    }
}
