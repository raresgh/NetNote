package client.scenes;

import client.MyFXML;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Singleton;
import javafx.stage.Stage;
import javafx.scene.Scene;

import java.util.Objects;
import java.util.ResourceBundle;

@Singleton
public class SceneController {
    private MyFXML fxml;
    private Scene createNoteScene;
    private Scene editCollectionsScene;
    private Scene shellScene;
    private Scene freshPopupScene;

    private ResourceBundle resourceBundle;

    public SceneController() {}

    public void initialize(MyFXML fxml) throws Exception {
        this.fxml = fxml;
        loadScenes();
    }

    private void loadScenes() throws Exception {
        fxml.load(MarkdownEditorCtrl.class, "client", "scenes", "MarkdownEditor.fxml");
        fxml.load(SideMenuCtrl.class, "client", "scenes", "SideMenu.fxml");

        shellScene
                = new Scene(fxml.load(ApplicationShellCtrl.class, "client", "scenes", "ApplicationShell.fxml").getValue());
        shellScene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/client/scenes/styles.css")).toExternalForm());
        createNoteScene
                = new Scene(fxml.load(CreateNoteCtrl.class, "client", "scenes", "CreateNote.fxml").getValue());
        createNoteScene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/client/scenes/styles.css")).toExternalForm());
        editCollectionsScene
                = new Scene(fxml.load(EditCollectionsCtrl.class, "client", "scenes", "EditCollections.fxml").getValue());
        editCollectionsScene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/client/scenes/styles.css")).toExternalForm());
        freshPopupScene
                = new Scene(fxml.load(FreshStartPopupCtrl.class, "client", "scenes", "FreshStartPopup.fxml").getValue());
        freshPopupScene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("/client/scenes/styles.css")).toExternalForm());

    }

    public Scene getShellScene() { return shellScene; }
    public Scene getCreateNoteScene() { return createNoteScene; }
    public Scene getEditCollectionsScene() { return editCollectionsScene; }
    public Scene getFreshPopupScene() { return freshPopupScene; }

    public void switchToShell(Stage primaryStage) {
        primaryStage.setMinWidth(650);
        primaryStage.setMinHeight(350);
        primaryStage.setScene(shellScene);
        primaryStage.setTitle("Net Note");
        primaryStage.show();
    }
    public void switchToCreateNote() {
        Stage stage = new Stage();
        stage.setTitle("Create Note");
        stage.setScene(createNoteScene);
        stage.show();
    }
    public void switchToEditCollections() {
        Stage stage = new Stage();
        stage.setTitle("Edit Collections");
        stage.setScene(editCollectionsScene);
        stage.show();
    }
    public void switchToFreshStartPopup() {
        Stage stage = new Stage();
        stage.setTitle("Fresh Start Popup");
        stage.setScene(freshPopupScene);
        stage.show();
    }
}
