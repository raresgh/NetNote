package client.scenes;

import client.services.ConfigService;
import commons.CollectionDetails;
import client.services.CollectionManager;
import com.google.inject.Inject;
import com.google.inject.Provider;
import commons.Collection;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.*;


public class EditCollectionsCtrl {
    @FXML
    public Button makeDefaultButton;
    @FXML
    private ListView<String> collectionListView;

    @FXML
    private TextField collectionTitleTextField;

    @FXML
    private TextField serverUrlTextField;

    @FXML
    private Text collectionServerStatusTextField;

    @FXML
    private Text titleText;

    @FXML
    private Text serverText;

    @FXML
    private Text statusText;

    @FXML
    private Button addCollectionButton;

    @FXML
    private Button saveButton;

    @FXML
    private Button removeCollectionButton;

    @FXML
    private Pane editCollectionsPane;

    private List<Collection> cachedServerCollections = new ArrayList<>();
    private ConfigService configService;
    private CollectionManager collectionManager;
    private Provider<ApplicationShellCtrl> applicationShellCtrl;
    private CreateNoteCtrl createNoteCtrl;
    private List<Collection> collections;
    private Timeline timeline;
    private int status;

    /**
     * Constructor for Collection Editing Control
     * @param collectionManager manager for collection operations
     */
    @Inject
    public EditCollectionsCtrl(
            ConfigService configService,
            CollectionManager collectionManager,
            Provider<ApplicationShellCtrl> applicationShellCtrl,
            CreateNoteCtrl createNoteCtrl
    ) {
        this.configService = configService;
        this.collectionManager = collectionManager;
        this.applicationShellCtrl = applicationShellCtrl;
        this.createNoteCtrl = createNoteCtrl;
        status = 0;
    }

    /**
     * Fetches collections so they are up to date
     * takes all of their titles and puts them in the listView for selection
     */
    public void initialize() {
        setCollectionListView();

        collectionListView.getSelectionModel().selectedItemProperty().addListener((_, _, newValue) -> {
            if(newValue != null) {
                selectCollection(newValue);
            }
        });

        editCollectionsPane.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if(event.getCode() == KeyCode.ESCAPE) {
                closePane();
            }
        });

        //attempt at periodically updating the server status field, creates errors at startup
        //I don't get how the error takes place at startup since the timer should only start when you open the window
        Duration duration = Duration.seconds(0.5);
        this.timeline = new Timeline(new KeyFrame( duration, event -> {
            updateServerStatusField();
        }
        ));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void selectCollection(String collectionName) {
        Optional<Collection> c = collections.stream()
                .filter(x -> x.getName().equals(collectionName))
                .findFirst();
        if(c.isPresent()) {
            Collection collection = c.get();
            collectionTitleTextField.setText(collection.getName());
            serverUrlTextField.setText(collectionManager.getCollectionDetails(collection).getServerURL());
        }
    }

    private void loadConfigCollections() {
        collectionManager.initializeConnections(configService.getCollectionDetailsList());
        Map<CollectionDetails, Collection> collections = collectionManager.getCollections();

        this.collections = new ArrayList<>(collections.values());
    }

    private void setCollectionListView() {
        loadConfigCollections();
        List<String> collectionNames = collections.stream()
                .map(collection -> collection.getName())
                .toList();

        collectionListView.getItems().setAll(collectionNames);
        applicationShellCtrl.get().setComboBox();
        createNoteCtrl.initialize();
    }

    private void resetFields() {
        collectionTitleTextField.setText("");
        serverUrlTextField.setText("");
        collectionListView.getSelectionModel().clearSelection();
    }

    public void addCollectionClick() {
        resetFields();
    }

    private void updateServerStatusField() {
        ResourceBundle resourceBundle = applicationShellCtrl.get().getResourceBundle();
        //saving all fields for consistency
        String serverUrl = serverUrlTextField.getText();
        String collectionTitle = collectionTitleTextField.getText();
        new Thread(() -> {
            try {
                if (!collectionManager.pingServer(serverUrl)) {
                    updateServerStatusText(resourceBundle.getString("server.notReachable"));
                    return;
                }

                //cache server collections if not already cached
                if (cachedServerCollections.isEmpty()) {
                    cachedServerCollections = loadServerCollections();
                }

                Optional<Collection> colClient = collections.stream()
                        .filter(x -> x.getName().equals(collectionTitle))
                        .findFirst();
                Optional<Collection> colServer = loadServerCollections().stream()
                        .filter(x -> x.getName().equals(collectionTitle))
                        .findFirst();

                if (colServer.isPresent()) {
                    if (colClient.isEmpty()) {
                        updateServerStatusText(resourceBundle.getString("server.readyToAdd"));
                        status = 1;
                    } else {
                        updateServerStatusText(resourceBundle.getString("server.exists"));
                        status = 2;
                    }
                } else {
                    updateServerStatusText(resourceBundle.getString("server.readyToCreate"));
                    status = 3;
                }
            } catch (Exception e) {
                updateServerStatusText(resourceBundle.getString("server.error"));
                status = 4;
            }
        }).start();

    }

    private void updateServerStatusText(String status) {
        javafx.application.Platform.runLater(() -> collectionServerStatusTextField.setText(status));
    }

    public void closePane() {
        Stage stage = (Stage) editCollectionsPane.getScene().getWindow();
        stage.close();
    }

    public void saveButtonClick() {
        ResourceBundle resourceBundle = applicationShellCtrl.get().getResourceBundle();
        String serverUrl = serverUrlTextField.getText();
        String collectionTitle = collectionTitleTextField.getText();
        if(!validateFields()){
            showPopup(resourceBundle.getString("removeCollectionError.title"), resourceBundle.getString("saveCollection.invalidField"));
            return;
        }
        Optional<Collection> colClient = collections.stream().
                filter(x -> x.getName().equals(collectionTitle)).findFirst();
        Optional<Collection> colServer = loadServerCollections().stream()
                .filter(x -> x.getName().equals(collectionTitle)).findFirst();


        if(status == 1){
            CollectionDetails cd = new CollectionDetails(serverUrl, colServer.get().getId());
            configService.addCollectionToConfig(cd);
            setCollectionListView();
            Collection createdCollection = collectionManager.getCollection(cd);
            selectCollection(createdCollection.getName());
            return;
        }
        if(status == 3){
            // server exists but collection does not, so we both create collection on server and add to config
            if(!collectionManager.checkUniqueName(serverUrl,collectionTitle)){
                showPopup(resourceBundle.getString("removeCollectionError.title"), resourceBundle.getString("saveCollection.nameTaken"));
                return;
            }
            if(collectionTitle.isBlank()){
                showPopup(resourceBundle.getString("removeCollectionError.title"), resourceBundle.getString("saveCollection.empty"));
                return;
            }
            // if name is unique we can move on to creating+adding the collection
            Collection collectionNoID = new Collection(collectionTitle, new ArrayList<>()); // create empty collection
            Collection collectionWithID = collectionManager.addCollection(serverUrl, collectionNoID).readEntity(Collection.class); // push it to db
            CollectionDetails cd = new CollectionDetails(serverUrl, collectionWithID.getId()); //only then can we get its id
            configService.addCollectionToConfig(cd);
            setCollectionListView();
            selectCollection(collectionWithID.getName());
            return;
        }
    }

    public void removeCollectionClick() {
        ResourceBundle resourceBundle = applicationShellCtrl.get().getResourceBundle();
        String serverUrl = serverUrlTextField.getText();
        String collectionTitle = collectionTitleTextField.getText();
        Optional<Collection> colClient = collections.stream().
                filter(x -> x.getName().equals(collectionTitle)).findFirst();
        Optional<Collection> colServer = loadServerCollections().stream()
                .filter(x -> x.getName().equals(collectionTitle)).findFirst();
        if(colServer.isEmpty()) {
            return;
        }
        CollectionDetails cd = new CollectionDetails(serverUrl, colServer.get().getId());
        if(!configService.getCollectionDetailsList().contains(cd)){
            showPopup(resourceBundle.getString("removeCollectionError.title"), resourceBundle.getString("removeCollectionError.notExist"));
            return;
        }

        if(configService.getDefaultCollectionDetails().equals(cd)) {
            showPopup(resourceBundle.getString("removeCollectionError.title"), resourceBundle.getString("removeCollectionError.cannotRemove"));
            return;
        }
        boolean ok = showConfirmationDialog();
        if(!ok) {
            return;
        }
        configService.removeCollectionFromConfig(cd);
        setCollectionListView();
        resetFields();
    }

    public void makeDefaultClick() {
        ResourceBundle resourceBundle = applicationShellCtrl.get().getResourceBundle();
        String serverUrl = serverUrlTextField.getText();
        String collectionTitle = collectionTitleTextField.getText();

        Optional<Collection> colClient = collections.stream().
                filter(x -> x.getName().equals(collectionTitle)).findFirst();
        Optional<Collection> colServer = loadServerCollections().stream()
                .filter(x -> x.getName().equals(collectionTitle)).findFirst();
        if(colServer.isEmpty()) {
            return;
        }
        CollectionDetails cd = new CollectionDetails(serverUrl, colServer.get().getId());
        if(!configService.getCollectionDetailsList().contains(cd)){
            showPopup(resourceBundle.getString("removeCollectionError.title"), resourceBundle.getString("removeCollectionError.defaultNotExist"));
        }
        configService.setDefaultCollection(cd);
        showAlertFeedback("editCollectionCtrl.defaultColSuccess", collectionTitle);
    }

    private boolean validateURl(String urlString) {
        try {
            new URL(urlString).toURI();
            return true;
        } catch (URISyntaxException | MalformedURLException e) {
            return false;
        }
    }

    private boolean validateFields() {
        return !collectionTitleTextField.getText().isEmpty() && !serverUrlTextField.getText().isEmpty();
    }

    private void showPopup(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public List<Collection> loadServerCollections() {
        return collectionManager.getAllCollections(configService.getDefaultCollectionDetails());
    }

    public boolean showConfirmationDialog() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        ResourceBundle resourceBundle = applicationShellCtrl.get().getResourceBundle();
        alert.setTitle(resourceBundle.getString("sideMenuCtrl.confirmTitle"));
        alert.setHeaderText(null); // No header text
        alert.setContentText(resourceBundle.getString("editCollectionsCtrl.confirmTextCollection"));
        ButtonType result = alert.showAndWait().orElse(ButtonType.CANCEL);
        return result == ButtonType.OK;
    }


    public void showAlertFeedback(String text, String colTitle) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        ResourceBundle resourceBundle = applicationShellCtrl.get().getResourceBundle();
        alert.setTitle(resourceBundle.getString("sideMenuCtrl.feedbackTitle"));
        alert.setHeaderText(null);
        alert.setContentText(colTitle + " " + resourceBundle.getString(text));
        alert.show();
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(3), _ -> alert.close()));
        timeline.setCycleCount(1);
        timeline.play();
    }

    public void updateLanguage(ResourceBundle resourceBundle) {
        addCollectionButton.setText(resourceBundle.getString("addCollectionButton.text"));
        removeCollectionButton.setText(resourceBundle.getString("removeCollectionButton.text"));
        collectionTitleTextField.setPromptText(resourceBundle.getString("collectionTitleTextField.promptText"));
        serverUrlTextField.setPromptText(resourceBundle.getString("serverUrlTextField.promptText"));
        makeDefaultButton.setText(resourceBundle.getString("makeDefaultButton.text"));
        saveButton.setText(resourceBundle.getString("saveButton.text"));
        titleText.setText(resourceBundle.getString("edit.title"));
        serverText.setText(resourceBundle.getString("edit.server"));
        statusText.setText(resourceBundle.getString("edit.status"));
    }
}
