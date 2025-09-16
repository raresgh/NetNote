package client.scenes;

import client.services.SyncService;
import commons.CollectionDetails;
import client.services.ConfigService;
import client.services.CollectionManager;
import client.services.NoteService;
import com.google.inject.Inject;
import commons.Collection;
import commons.Note;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

/**
 * Controller class for the application shell.
 * Manages the top bar, side menu and central content area of the application.
 */
public class ApplicationShellCtrl {
    @FXML
    private BorderPane rootPane;

    @FXML
    private MenuBar menuBar;
    @FXML
    private Menu note;
    @FXML
    private Menu edit;
    @FXML
    private Menu help;
    @FXML
    private MenuItem undo;
    @FXML
    private MenuItem redo;
    @FXML
    private MenuItem about;
    @FXML
    private ComboBox<String> changeLanguage;

    @FXML
    private TextField searchBar;

    @FXML
    private Button searchButton;

    @FXML
    private ComboBox<String> comboBox;

    @FXML
    private MenuItem newNoteMenuItem;

    @FXML
    private MenuItem exitNoteMenuItem;

    private final MarkdownEditorCtrl editorCtrl;
    @FXML
    private Button editCollectionsButton;

    private final SceneController sceneCtrl;
    private final SideMenuCtrl sideMenuCtrl;
    private final EditCollectionsCtrl editCollectionsCtrl;
    private final CollectionManager collectionManager;
    private ConfigService configService;
    @Inject
    private CreateNoteCtrl createNoteCtrl;
    @Inject
    private FreshStartPopupCtrl freshStartPopupCtrl;
    private final NoteService noteService;
    private final SyncService syncService;
    private Collection currentCollection;
    private String language;
    private ResourceBundle resourceBundle;

    /**
     * Constructs the MarkdownShellCtrl with a reference to the editor controller.
     *
     * @param editorCtrl the MarkdownEditorCtrl responsible for handling the central editor, inferred because
     *                   `MarkdownEditorCtrl` is another Singleton
     */
    @Inject
    public ApplicationShellCtrl(
        SceneController sceneCtrl,
        MarkdownEditorCtrl editorCtrl,
        SideMenuCtrl sideMenuCtrl,
        EditCollectionsCtrl editCollectionsCtrl,
        CollectionManager collectionManager,
        ConfigService configService,
        NoteService noteService,
        SyncService syncService
    ) {
        this.sceneCtrl = sceneCtrl;
        this.editorCtrl = editorCtrl;
        this.sideMenuCtrl = sideMenuCtrl;
        this.editCollectionsCtrl = editCollectionsCtrl;
        this.collectionManager = collectionManager;
        this.configService = configService;
        this.noteService = noteService;
        this.syncService = syncService;
    }


    /**
     * Initializes the stage layout and sets up the embedded editor.
     *
     *
     *
     */
    public void initialize() throws IOException {
        // Initialize the editor and load it into the center of the application shell
        editorCtrl.initialize();
        sideMenuCtrl.initialize();
        rootPane.setCenter(editorCtrl.getEditorView());
        rootPane.setLeft(sideMenuCtrl.getSideMenuView());
        currentCollection = collectionManager.getCollection(configService.getDefaultCollectionDetails());
        ImageView image = new ImageView(new Image("client/images/search.png"));
        image.setFitHeight(20);
        image.setFitWidth(20);
        searchButton.setGraphic(image);
        setComboBox();

        comboBox.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if(event.getCode() == KeyCode.ENTER) {
                comboBox.show();
            }
        });
        changeLanguage.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if(event.getCode() == KeyCode.ENTER) {
                changeLanguage.show();
            }
        });

        ImageView image1 = new ImageView(new Image("client/images/edit.png"));
        image1.setFitWidth(20);
        image1.setFitHeight(20);
        editCollectionsButton.setGraphic(image1);

        searchButton.setOnAction(event -> {
            sideMenuCtrl.filterNotes(searchBar.getText());
        });

        searchBar.textProperty().addListener((observable, oldValue, newValue) -> {
            sideMenuCtrl.filterNotes(newValue);
        });

        editCollectionsButton.setOnAction(event -> {
            openCollectionsMenu();
            return;
        });
        setChangeLanguage();
        updateLanguage(readCurrentLanguage());
        rootPane.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if(event.isControlDown() && event.getCode() == KeyCode.N) {
                sideMenuCtrl.createNoteButtonFocus();
            }
            if(event.getCode() == KeyCode.ESCAPE) {
                searchBarFocus();
            }
        });
    }

    public void searchBarFocus() {
        searchBar.requestFocus();
    }

    public void setChangeLanguage() {
        Map<String, String> languageFlags = Map.of(
                "English", "client/images/america.png",
                "Dutch", "client/images/netherlands.png",
                "German", "client/images/germany.png",
                "French", "client/images/france.png"
        );

        changeLanguage.getItems().setAll(languageFlags.keySet());
        changeLanguage.setCellFactory(comboBox -> new ListCell<>() {
            private final ImageView imageView = new ImageView();

            @Override
            protected void updateItem(String language, boolean empty) {
                super.updateItem(language, empty);
                if (empty || language == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    imageView.setImage(new Image(languageFlags.get(language)));
                    imageView.setFitHeight(20);
                    imageView.setFitWidth(20);
                    setGraphic(imageView);
                    setText(language);
                }
            }
        });

        changeLanguage.setButtonCell(new ListCell<>() {
            private final ImageView imageView = new ImageView();

            @Override
            protected void updateItem(String language, boolean empty) {
                super.updateItem(language, empty);
                if (empty || language == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    imageView.setImage(new Image(languageFlags.get(language)));
                    imageView.setFitHeight(20);
                    imageView.setFitWidth(20);
                    setGraphic(imageView);
                    setText(language);
                }
            }
        });
        changeLanguage.getSelectionModel().selectedItemProperty().addListener((_, _, newValue) -> {
            if(newValue != null) {
                if(newValue.equals("English")) {
                    try {
                        updateLanguage("en");
                        configService.writeCurrentLanguage("en");
                        ImageView image = new ImageView(new Image("client/images/america.png"));
                        image.setFitHeight(20);
                        image.setFitWidth(20);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
                else if(newValue.equals("Dutch")) {
                    try {
                        updateLanguage("nl");
                        configService.writeCurrentLanguage("nl");
                        ImageView image = new ImageView(new Image("client/images/netherlands.png"));
                        image.setFitHeight(20);
                        image.setFitWidth(20);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
                else if(newValue.equals("French")){
                    try {
                        updateLanguage("fr");
                        configService.writeCurrentLanguage(("fr"));
                        ImageView image = new ImageView(new Image("client/images/france.png"));
                        image.setFitHeight(20);
                        image.setFitWidth(20);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
                else {
                    try {
                        updateLanguage("de");
                        configService.writeCurrentLanguage(("de"));
                        ImageView image = new ImageView(new Image("client/images/germany.png"));
                        image.setFitHeight(20);
                        image.setFitWidth(20);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });
    }

    /**
     * This method is to set up the ComboBox which allows users to switch from collections.
     */
    public void setComboBox() {
        Map<CollectionDetails, Collection> allCollections = collectionManager.getCollections();
        List<Collection> collections = getCollections(allCollections);
        List<String> names = getNames(collections);
        comboBox.getItems().setAll(names);
        comboBox.getSelectionModel().selectedItemProperty().addListener((_, _, newValue) -> {
            if (newValue != null) {
                if (newValue.equals("All collections")) {
                    setSideMenuMenuViewAll();
                } else {
                    setSideMenuListView(newValue, collections);
                }
            }
        });
        if(comboBox.getSelectionModel().getSelectedItem() != null) {
            comboBox.getSelectionModel().select(currentCollection.getName());
        } else {
            comboBox.getSelectionModel().select(collectionManager.getCollection(configService.getDefaultCollectionDetails()).getName());
        }
    }

    public String getComboBox() {
        return comboBox.getSelectionModel().getSelectedItem();
    }

    /**
     * This method is to extract only the Name of the collection for each collection
     * @param collections List of collections
     * @return list of strings
     */
    public List<String> getNames(List<Collection> collections) {
        List<String> titles = new ArrayList<>();
        titles.add("All collections");
        for (Collection collection : collections) {
            titles.add(collection.getName());
        }
        return titles;
    }

    /**
     * This method is supposed to filter through the hash map and covert it into a list of Collections.
     * @param allCollections Map<Long, Collection>
     * @return List of Collection
     */
    public List<Collection> getCollections(Map<CollectionDetails, Collection> allCollections) {
        List<Collection> collections = new ArrayList<>();
        for (Map.Entry<CollectionDetails, Collection> entry : allCollections.entrySet()) {
            collections.add(entry.getValue());
        }
        return collections;
    }

    /**
     * This method is to set the side menu to the collection that is selected by the user
     * @param collectionName
     * @param collections
     */
    public void setSideMenuListView(String collectionName, List<Collection> collections){
        onClick(collectionName, collections);
        sideMenuCtrl.setListView(currentCollection);
        sideMenuCtrl.refreshView();
        sideMenuCtrl.setCurrentNote(null);
        editorCtrl.clear();
    }

    /**
     * This method is used to return the current collection.
     * @param collectionName String
     * @param collections List of Collections
     */
    public void onClick(String collectionName, List<Collection> collections) {
        for(Collection collection : collections) {
            if(collection.getName().equals(collectionName)) {
                currentCollection = collectionManager.getCollection(collection);
                syncService.sendSelectionToServer(collection.getId(), -1);
            }
        }
    }

    public Collection getCurrentCollection() {
        return currentCollection;
    }

    public void openCollectionsMenu(){
//        Stage stage =  new Stage();
//        stage.setScene(Main.getEditCollectionsScene());
//        stage.setTitle("Edit Collections");
//        stage.show();
        sceneCtrl.switchToEditCollections();
        editCollectionsCtrl.initialize();
        editCollectionsCtrl.updateLanguage(resourceBundle);
    }

    public void createNote(ActionEvent actionEvent) {
        sideMenuCtrl.createNote(new ActionEvent());
    }

    public void exitApplication(ActionEvent actionEvent) {
        System.exit(0);
    }


    public void showAboutDialog(ActionEvent actionEvent) {
        Stage aboutStage = new Stage();
        aboutStage.setTitle(resourceBundle.getString("about.title"));
        BorderPane pane = new BorderPane();
        aboutStage.setScene(new Scene(pane, 300, 200));
        aboutStage.show();
    }

    public void setSideMenuMenuViewAll() {
        Map<CollectionDetails, Collection> allCollections = collectionManager.getCollections();
        List<Collection> collections = getCollections(allCollections);
        List<Note> notes = new ArrayList<>();
        for(Collection collection : collections) {
            notes.addAll(collection.getNotes());
        }
        //System.out.println(notes.size());
        sideMenuCtrl.setListViewAll(notes);
    }

    public String readCurrentLanguage() throws IOException {
        language = configService.getCurrentLanguage();
        setSelectedLanguageImage(language);
        return language;
    }

    public void setSelectedLanguageImage(String s) {
        ImageView image = new ImageView();
        if(s.equals("en")) {
            image = new ImageView(new Image("client/images/america.png"));
        } else if(s.equals("de")) {
            image = new ImageView(new Image("client/images/germany.png"));
        } else if(s.equals("fr")) {
            image = new ImageView(new Image("client/images/france.png"));
        }
        else {
            image = new ImageView(new Image("client/images/netherlands.png"));
        }
        image.setFitHeight(20);
        image.setFitWidth(20);
    }

    public ResourceBundle getResourceBundle() {
        return resourceBundle;
    }

    public void updateLanguage(String language) throws IOException {
        this.resourceBundle = ResourceBundle.getBundle("client.languages.lang", new Locale(language));

        newNoteMenuItem.setText((resourceBundle.getString("menu.newNote")));
        exitNoteMenuItem.setText(resourceBundle.getString("menu.exit"));
        note.setText(resourceBundle.getString("menu.note"));
        edit.setText(resourceBundle.getString("menu.edit"));
        undo.setText(resourceBundle.getString("menu.undo"));
        redo.setText(resourceBundle.getString("menu.redo"));
        help.setText(resourceBundle.getString("menu.help"));
        about.setText(resourceBundle.getString("menu.about"));
        searchBar.setPromptText(resourceBundle.getString("searchBar.promptText"));
        searchButton.setText(resourceBundle.getString("searchButton.text"));
        editCollectionsButton.setText(resourceBundle.getString("editCollectionsButton.text"));
        comboBox.setPromptText(resourceBundle.getString("comboBox.defaultCollection"));
        changeLanguage.setPromptText(resourceBundle.getString("changeLanguage.text"));
        editorCtrl.updateLanguage(resourceBundle);
        sideMenuCtrl.updateLanguage(resourceBundle);
    }
}
