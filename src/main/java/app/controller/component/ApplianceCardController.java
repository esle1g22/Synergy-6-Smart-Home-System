package app.controller.component;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class ApplianceCardController {

    @FXML private ImageView applianceIcon;
    @FXML private Label nameLabel;
    @FXML private Label locationLabel;
    @FXML private Label powerLabel;
    @FXML private ToggleButton switchToggle;

    // UI-only setter
//    public void setData(String name, String location, String powerText, boolean isOn) {
//        nameLabel.setText(name);
//        locationLabel.setText(location);
//        powerLabel.setText(powerText);
//        switchToggle.setSelected(isOn);
    public void setData(String name, String location, String powerText, boolean isOn) {
        nameLabel.setText(name);
        locationLabel.setText(location);
        powerLabel.setText(powerText);

        switchToggle.setSelected(isOn);
        switchToggle.setText(isOn ? "ON" : "OFF");

        // Placeholder icon (optional)
        // Put a placeholder image in resources/images/placeholder.png if you want
        try {
            Image img = new Image(getClass().getResourceAsStream("/images/placeholder.png"));
            applianceIcon.setImage(img);
        } catch (Exception ignored) {
            // If no placeholder file exists, leave it empty
        }
    }

//    @FXML
//    private void onToggle() {
//        // UI-only for now
//        System.out.println(nameLabel.getText() + " switched " + (switchToggle.isSelected() ? "ON" : "OFF"));
//    }
@FXML
private void onToggle() {
    if (switchToggle.isSelected()) {
        switchToggle.setText("ON");
    } else {
        switchToggle.setText("OFF");
    }
}
}