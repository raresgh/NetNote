package client.scenes;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.util.ResourceBundle;


public class FreshStartPopupCtrl {
    @FXML
    private Button yesButton;
    @FXML
    private Button noButton;
    @FXML
    private Text freshStartPopup;

    @FXML
    private void handleYesButtonAction() {
        closeWindow();
    }

    @FXML
    private void handleNoButtonAction() {
        System.exit(0);
    }

    private void closeWindow() {
        Stage stage = (Stage) yesButton.getScene().getWindow();
        stage.close();
    }

    public void updateLanguage(ResourceBundle resourceBundle) {
        yesButton.setText(resourceBundle.getString("button.yes"));
        noButton.setText(resourceBundle.getString("button.no"));
        freshStartPopup.setText(resourceBundle.getString("freshStartPopup.text"));
    }
}
