package client.scenes;

import client.services.ConfigService;
import commons.CollectionDetails;
import client.MyModule;
import client.services.CollectionManager;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Provider;
import commons.Collection;
import commons.Note;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.fxml.FXML;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import org.checkerframework.checker.units.qual.A;
import org.checkerframework.checker.units.qual.K;

import java.util.*;

import static com.google.inject.Guice.createInjector;

public class CreateNoteCtrl {
    @FXML
    public Pane pane;
    @FXML
    public TextField titleField;
    @FXML
    public TextArea contentArea;
    @FXML
    public ListView<String> listView;
    @FXML
    public Button save;
    private static final Injector INJECTOR = createInjector(new MyModule());
    private Note note;

    private final CollectionManager collectionManager;

    private Long selectedCollectionId; // Store the selected collection ID
    private String selectedCollectionTitle; // Store the selected collection title
    @Inject
    private Provider <ApplicationShellCtrl> applicationShellCtrlProvider;

    SideMenuCtrl sideMenuCtrl;
    ConfigService configService;

    @Inject
    public CreateNoteCtrl(
            ConfigService configService,
            CollectionManager collectionManager,
            SideMenuCtrl sideMenuCtrl,
            Provider<ApplicationShellCtrl> applicationShellCtrlProvider) {
        this.configService = configService;
        this.collectionManager = collectionManager;
        this.sideMenuCtrl = sideMenuCtrl;
        this.applicationShellCtrlProvider = applicationShellCtrlProvider;
    }

    @FXML
    public void initialize() {
        Map<CollectionDetails, Collection> allCollections = collectionManager.getCollections();
        List<Collection> collections = getCollections(allCollections);
        List<String> names = getNames(collections);

        selectedCollectionId = configService.getDefaultCollectionDetails().getCollectionId();
        contentArea.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if(event.isControlDown() && event.getCode() == KeyCode.TAB) {
                event.consume();
                listViewFocus();
            }
        });
        pane.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if(event.getCode() == KeyCode.ESCAPE) {
                closePane();
            }
        });

        ToggleGroup toggleGroup = new ToggleGroup();
        listView.getItems().setAll(names);
        listView.setCellFactory(lv -> new ListCell<>() {
            private final RadioButton radioButton = new RadioButton();

            {
                radioButton.setToggleGroup(toggleGroup);
                radioButton.setOnAction(event -> {
                    String collectionTitle = getItem();
                    if (collectionTitle != null) {
                        selectedCollectionTitle = collectionTitle;
                        for (Collection collection : collections) {
                            if (collectionTitle.equals(collection.getName())) {
                                selectedCollectionId = collection.getId();
                                break;
                            }
                        }
                    }
                    printSelectedCollection();
                    //System.out.println("Selected collection: " + selectedCollectionTitle + " (ID: " + selectedCollectionId + ")");
                });
                radioButton.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                    if(event.getCode() == KeyCode.TAB) {
                        saveFocus();
                    }
                });
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    radioButton.setText(item);
                    radioButton.setSelected(item.equals(selectedCollectionTitle));
                    setGraphic(radioButton);
                }
            }
        });
    }

    public void listViewFocus() {
        listView.requestFocus();
    }

    public void closePane() {
        Stage stage = (Stage) pane.getScene().getWindow();
        stage.close();
    }

    public void saveFocus() {
        save.requestFocus();
    }

    @FXML
    public void saveNote(ActionEvent event) {
//        if (selectedCollectionId == null || selectedCollectionTitle == null) {
//            Alert alert = new Alert(Alert.AlertType.INFORMATION);
//            alert.setTitle("No collection selected");
//
//            alert.setHeaderText(null);
//            alert.setContentText("Please select a collection before saving the note.");
//
//            alert.showAndWait();
//            return;
//        }

        String title = titleField.getText().strip();
        String content = contentArea.getText();
        Note note = new Note(title, content);
        System.out.println(note);
        this.note = note;

        CollectionDetails collectionDetails = null;
        for (CollectionDetails colDet : configService.getCollectionDetailsList()) {
            if (selectedCollectionId.equals(colDet.getCollectionId())) {
                collectionDetails = colDet;
                break;
            }
        }

        if (titleField.getText().strip().isEmpty()) {
            sideMenuCtrl.showAlertError("sideMenuCtrl.emptyTitleError");
        } else {
            try {
                boolean ok = false;
                if(collectionDetails != null) {
                    ok = collectionManager.addNote(collectionDetails, note);
//                    Collection collection = applicationShellCtrlProvider.get().getCurrentCollection();
//                    collection.addNote(note);
                } else {
                    sideMenuCtrl.showAlertError("sideMenuCtrl.blank");
                }
                titleField.clear();
                contentArea.clear();
                if(ok) {
                    sideMenuCtrl.showAlertFeedback("sideMenuCtrl.noteAdded");
                } else {
                    sideMenuCtrl.showAlertError("sideMenuCtrl.addNoteError");
                }

                System.out.println("Note added successfully to collection: " + selectedCollectionTitle);
            } catch (RuntimeException e) {
                sideMenuCtrl.showAlertError("sideMenuCtrl.alreadyExists");
            }
        }

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
        sideMenuCtrl.refreshView();
    }

    public Note getNote() {
        return note;
    }


    public List<Collection> getCollections(Map<CollectionDetails, Collection> allCollections) {
        List<Collection> collections = new ArrayList<>();
        for (Map.Entry<CollectionDetails, Collection> entry : allCollections.entrySet()) {
            collections.add(entry.getValue());
        }
        return collections;
    }

    public List<String> getNames(List<Collection> collections) {
        List<String> titles = new ArrayList<>();
        for (Collection collection : collections) {
            titles.add(collection.getName());
        }
        return titles;
    }

    public void printSelectedCollection() {
        if (selectedCollectionId == null) {
            System.out.println("No collections selected.");
        } else {
            System.out.println("Selected collection: " + selectedCollectionTitle + " (ID: " + selectedCollectionId + ")");
        }
    }

    public void updateLanguage(ResourceBundle resourceBundle) {
        titleField.setPromptText(resourceBundle.getString("titleField.promptText"));
        contentArea.setPromptText(resourceBundle.getString("contentArea.promptText"));
        save.setText(resourceBundle.getString("createNoteCtrl.save"));
    }
}


