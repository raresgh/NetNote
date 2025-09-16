package client.scenes;

import client.services.SyncService;
import commons.CollectionDetails;
import client.services.ConfigService;
import client.services.CollectionManager;
import client.services.NoteService;
import com.google.inject.Inject;
import com.google.inject.Provider;
import commons.Collection;
import commons.Note;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.google.inject.Guice.createInjector;

public class SideMenuCtrl {
    private static final Pattern TAG_PATTERN = Pattern.compile("#(\\w+)");

    private static int _debugListenres = 0;
    private static boolean _listenersInitialized = false;
    @FXML
    public Button createNoteButton;

    @FXML
    private Button tagsButton;

    @FXML
    private ListView<String> listView;

    @FXML
    private Parent sideMenuView;

    private boolean tagsMenuShown = false;

    @FXML
    private Button refreshButton;
    private Timeline syncTimeLine;
    private final CollectionManager collectionManager;
    private final SceneController sceneCtrl;

    private MarkdownEditorCtrl markdownEditorCtrl;
    private Note currentNote;
    private String currentQuery;
    private ConfigService configService;
    private NoteService noteService;
    private SyncService syncService;

    private Set<String> activeTags = new HashSet<>();

    private ContextMenu tagsContextMenu;

    @Inject
    private CreateNoteCtrl createNoteCtrl;

    Provider<ApplicationShellCtrl> applicationProvider;
    /**
     * This method is the constructor of the SideMenuCtrl
     * @param collectionManager I need this to initialize the default collection
     * @param markdownEditorCtrl I need this to get the text inside the MarkdownEditorCtrl to match the content inside the note.
     */
    @Inject
    public SideMenuCtrl(
            SceneController sceneCtrl,
            ConfigService configService,
            CollectionManager collectionManager,
            MarkdownEditorCtrl markdownEditorCtrl,
            NoteService noteService, Provider<ApplicationShellCtrl> applicationProvider,
            SyncService syncService
    ) {
        this.sceneCtrl = sceneCtrl;
        this.configService = configService;
        this.collectionManager = collectionManager;
        this.markdownEditorCtrl = markdownEditorCtrl;
        this.noteService = noteService;
        this.applicationProvider = applicationProvider;
        this.tagsContextMenu = new ContextMenu();
        this.syncService = syncService;
    }

    public SideMenuCtrl(
            ContextMenu tagsContextMenu,
            SceneController sceneCtrl,
            ConfigService configService,
            CollectionManager collectionManager,
            MarkdownEditorCtrl markdownEditorCtrl,
            NoteService noteService, Provider<ApplicationShellCtrl> applicationProvider
    ) {
        this.sceneCtrl = sceneCtrl;
        this.configService = configService;
        this.collectionManager = collectionManager;
        this.markdownEditorCtrl = markdownEditorCtrl;
        this.noteService = noteService;
        this.applicationProvider = applicationProvider;
        this.tagsContextMenu = new ContextMenu();
    }


    /**
     * This method initialized the SideMenu and also shows the default collection that we made
     */
    public void initialize() {
        ImageView image = new ImageView(new Image("client/images/refresh.png"));
        image.setFitHeight(20);
        image.setFitWidth(20);
        refreshButton.setGraphic(image);
        refreshButton.setText("Refresh");
        refreshButton.setContentDisplay(ContentDisplay.LEFT);
        refreshButton.setPrefWidth(100);
        List<Note> notes = loadNotes();

        List<String> titles = extractTitles(notes);
        listView.getItems().setAll(titles);

        addListener();

        sideMenuView.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if(event.isControlDown() && event.getCode() == KeyCode.N) {
                createNoteButtonFocus();
            }
            if(event.getCode() == KeyCode.ESCAPE) {
                applicationProvider.get().searchBarFocus();
            }
        });
        listView.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if(event.getCode() == KeyCode.RIGHT) {
                markdownEditorCtrl.markdownEditorFocus();
            }
        });

        listView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                String selectedTitle = listView.getSelectionModel().getSelectedItem();
                if (selectedTitle != null) {
                    promptRename(selectedTitle);
                }
            }
        });

        tagsButton.setOnAction(event -> {
            populateTagsContextMenu();

            if (!tagsMenuShown) {
                tagsContextMenu.show(tagsButton, javafx.geometry.Side.RIGHT, 0, 0);
            } else {
                tagsContextMenu.hide();
            }
        });

        tagsContextMenu.setOnShowing(event -> {
            tagsMenuShown = true;
        });

        tagsContextMenu.setOnHiding(event -> {
            tagsMenuShown = false;
        });
    }

    public void populateTagsContextMenu() {
        List<Note> notes = collectionManager.fetchCollection(getCurrentCollection().getDetails()).getNotes();
        tagsContextMenu.getItems().clear();

        Set<String> allTags = gatherAllTags(notes);

        for (String tag : allTags) {
            CheckMenuItem checkMenuItem = new CheckMenuItem(tag);
            checkMenuItem.setSelected(activeTags.contains(tag));

            checkMenuItem.setOnAction(event -> {
                if (checkMenuItem.isSelected()) {
                    activeTags.add(tag);
                } else {
                    activeTags.remove(tag);
                }
                filterNotesBySelectedTags(notes);
            });

            tagsContextMenu.getItems().add(checkMenuItem);
        }

        MenuItem clearItem = new MenuItem("Clear All Tags");

        clearItem.setOnAction(event -> {
            activeTags.clear();
            listView.getItems().setAll(extractTitles(loadNotes()));
        });

        tagsContextMenu.getItems().add(new SeparatorMenuItem());
        tagsContextMenu.getItems().add(clearItem);
    }

    public void createNoteButtonFocus() {
        createNoteButton.requestFocus();
    }

    public void tagsButtonFocus() {
        tagsButton.requestFocus();
    }

    private Set<String> gatherAllTags(List<Note> notes) {

        Set<String> result = new HashSet<>();

        for (Note note : notes) {
            String content = note.getContent();
            if (content != null) {
                Matcher matcher = TAG_PATTERN.matcher(content);
                while (matcher.find()) {
                    result.add(matcher.group(1));
                }
            }
        }

        return result;
    }

    public void filterNotesBySelectedTags(List<Note> notes) {
        if (activeTags.isEmpty()) {
            listView.getItems().setAll(extractTitles(notes));
            return;
        }

        Set<String> filteredNotes = new HashSet<>();
        List<Note> allNotes = new ArrayList<>(notes);

        for (String tag : activeTags) {
            allNotes = allNotes.stream()
                    .filter(note -> note.getContent().toLowerCase().contains("#" + tag.toLowerCase()))
                    .toList();
        }

        List<String> matchingContent = allNotes.stream()
                .map(Note::getTitle)
                .toList();
        for(String title : matchingContent) {
            if(!filteredNotes.contains(title)) {
                filteredNotes.add(title);
            }
        }

        listView.getItems().setAll(filteredNotes);
    }

    public void filterNotesByTag(String tag, List<Note> notes) {
        if (activeTags.contains(tag)) return;
        String selectedValue = applicationProvider.get().getComboBox();
        if (selectedValue.equals("All collections") ) {
            notes = collectionManager.fetchCollection(getCurrentCollection().getDetails()).getNotes();
        }

        List<String> filteredNotes = new ArrayList<>();
        List<Note> allNotes = new ArrayList<>(notes);

        if (tag == null || tag.isEmpty()) {
            filteredNotes = allNotes.stream().map(Note::getTitle).toList();
        } else {
            List<String> matchingContent = allNotes.stream()
                    .filter(note ->note.getContent().toLowerCase().contains("#" + tag.toLowerCase()))
                    .map(Note::getTitle)
                    .toList();

            for(String title : matchingContent) {
                if(!filteredNotes.contains(title)) {
                    filteredNotes.add(title);
                }
            }
        }
//        highlightMatches("#" + tag);
        activeTags.add(tag);
        listView.getItems().setAll(filteredNotes);
    }

    public void promptRename(String currentTitle) {
        TextInputDialog dialog = new TextInputDialog(currentTitle);
        ResourceBundle resourceBundle = applicationProvider.get().getResourceBundle();
        dialog.setTitle(resourceBundle.getString("rename.title"));
        dialog.setContentText(resourceBundle.getString("rename.text"));
        dialog.setHeaderText(null);
        dialog.setGraphic(null);


        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            String newTitle = result.get();
            for(Note note : getCurrentCollection().getNotes()) {
                if(note.getTitle().equals(newTitle)) {
                    showAlertError("sideMenuCtrl.alreadyExists");
                    return;
                }
            }
            if (!newTitle.isEmpty() && !newTitle.equals(currentTitle) && !newTitle.isBlank()) {
                renameNote(currentTitle, newTitle);
            } else {
                showAlertError("sideMenuCtrl.blank");
                System.out.println("Title unchanged or invalid.");
            }
        }
    }

    public void renameNote(String currentTitle, String newTitle) {
        boolean ok = false;
        Collection currentCollection = getCurrentCollection();
        String selectedValue = applicationProvider.get().getComboBox();
        CollectionDetails connection = currentCollection.getDetails();
        currentCollection = collectionManager.fetchCollection(connection);
        List<Collection> collections = collectionManager.getAllCollections(connection);

        if (selectedValue.equals("All collections") ) {
            for (var collection : collections) {
                for (Note note : collection.getNotes()) {
                    if (note.getTitle().equals(currentTitle)) {
                        currentCollection = collection;
                        break;
                    }
                }
            }
        } else {
            currentCollection = this.getCurrentCollection();
            System.out.println(currentCollection.getNotes());
        }
        currentCollection = collectionManager.fetchCollection(currentCollection.getDetails());
        Optional<Note> noteToRenameOptional;
        try {
            noteToRenameOptional = currentCollection.getNotes().stream()
                    .filter(note -> note.getTitle().equals(currentTitle))
                    .findFirst();
        } catch (NullPointerException e) {
            showAlertFeedback("sideMenuCtrl.noteUpdateFailed");
            return;
        }


        if (noteToRenameOptional.isPresent()) {
            Note noteToRename = noteToRenameOptional.get();
            noteToRename.setTitle(newTitle);
            ok = collectionManager.updateNote(currentCollection.getDetails(), noteToRename);
            int index = listView.getItems().indexOf(currentTitle);
            if (index != -1) {
                listView.getItems().set(index, newTitle);
                markdownEditorCtrl.setNoteTitle(newTitle);
            }
        } else {
            showAlertFeedback("sideMenuCtrl.noteUpdateFailed");
        }
        refreshView();
        if(ok) {
            System.out.println("currentTitle: " + currentTitle + " newTitle: " + newTitle);
            updateLinksInOtherNotes(currentTitle, newTitle, connection);
            showAlertFeedback("sideMenuCtrl.noteUpdated");
        } else {
            showAlertFeedback("sideMenuCtrl.noteUpdateFailed");
        }

    }

    private void updateLinksInOtherNotes(String oldTitle, String newTitle, CollectionDetails currentCollection) {
        String oldLink = "[[" + oldTitle + "]]";
        String newLink = "[[" + newTitle + "]]";

        var _collection = collectionManager.fetchCollection(currentCollection);

        for (Note note : _collection.getNotes()) {
            String content = note.getContent();

            if (content != null && content.contains(oldLink)) {
                String updatedContent = content.replace(oldLink, newLink);

                if (!updatedContent.equals(content)) {
                    note.setContent(updatedContent);
                    collectionManager.updateNote(currentCollection, note);
                    System.out.println("Updated links in note: " + note.getTitle());
                }
            }
        }

        for (var x : collectionManager.getCollections().entrySet()) {
            System.out.println(x.getKey() + ":  " + x.getValue().getName());
        }
    }

    /**
     * Returns the editor view for embedding into larger layouts.
     *
     * @return the Parent node of the editor view.
     */
    public Parent getSideMenuView() {
        return sideMenuView;
    }

    /**
     * Gets the current note (mostly for testing purposes)
     * @return the currently selected note
     */
    public Note getCurrentNote() {
        return currentNote;
    }

    public void setCurrentNote(Note note) {
        currentNote = note;
    }

    public  Collection getCurrentCollection() {
        ApplicationShellCtrl shellCtrl = applicationProvider.get();
        Collection collection = shellCtrl.getCurrentCollection();
        if(collection == null) {
            return collectionManager.getCollection(configService.getDefaultCollectionDetails());
        }
        return collectionManager.getCollection(collection);
    }

    /**
     * Gets the curent query (mostly for testing purposes)
     * @return the current (last used) search query
     */
    public String getCurrentQuery() {
        return currentQuery;
    }


    public ListView<String> getListView() {
        return listView;
    }

    /**
     * Retrieves all notes across all collections
     * @return List of notes
     */
    public List<Note> loadAllNotes() {
        List<Note> notes = new ArrayList<>();
        for (Map.Entry<CollectionDetails, Collection> entry : collectionManager.getCollections().entrySet()) {
            Collection collection = entry.getValue();
            if (collection.getNotes() != null) {
                notes.addAll(collection.getNotes());
            }
        }
        return notes;
    }

    /**
     * Filters the notes in the ListView based on the provided query.
     *
     * @param query The search term entered by the user.
     */
    public void filterNotes(String query) {
        String selectedValue = applicationProvider.get().getComboBox();
        List<Note> notes;
        if (selectedValue.equals("All collections") ) {
            notes = loadAllNotes();
        } else {
            notes = loadNotes();
        }
        currentQuery = query;
        List<String> filteredNotes = new ArrayList<>();
        List<Note> allNotes = new ArrayList<>(notes);

        if (query == null || query.isEmpty()) {
            filteredNotes = allNotes.stream().map(Note::getTitle).toList();
            System.out.println(filteredNotes.toString());
            System.out.println("Query is empty");
        } else {
            // Filter notes based on the search query
            List<String> matchingTitle = allNotes.stream()
                    .map(Note::getTitle)
                    .filter(note -> note.toLowerCase().contains(query.toLowerCase()))
                    .toList();
            //temporary list with matching content
            List<String> matchingContent = allNotes.stream()
                    .filter(note ->note.getContent().toLowerCase().contains(query.toLowerCase()))
                    .map(Note::getTitle)
                    .toList();

            for (String title : matchingTitle) {
                if(!filteredNotes.contains(title)) {
                    filteredNotes.add(title);
                }
            }
            for(String title : matchingContent) {
                if(!filteredNotes.contains(title)) {
                    filteredNotes.add(title);
                }
            }
        }
        highlightMatches(query);
        listView.getItems().setAll(filteredNotes);
    }

    /**
     * It was impossible to test this method as the MarkdownEditorCtrl could not be mocked.
     * So I kind of found a loophole to just return the note if the MarkdownEditor is null.
     *
     * @param title String on which the user click
     * @return your Current Note that the MarkdownEditor is showing
     */
    public void onClick(String title) {
        List<Note> notes = loadNotes();
        String selectedValue = applicationProvider.get().getComboBox();
        if (selectedValue.equals("All collections") ) {
            notes = loadAllNotes();
        }
        for(Note note : notes) {
            if(note.getTitle().equals(title)) {
                Collection currentCollection = getCurrentCollection();
                if (selectedValue.equals("All collections") ) {
                    for (Map.Entry<CollectionDetails, Collection> entry : collectionManager.getCollections().entrySet()) {
                        Collection collection = entry.getValue();
                        note = getTargetNote(title, collection);
                        if (note != null ) {
                            currentCollection = collection;
                            break;
                        }
                        System.out.println(collection);
                    }
                }
                assert note != null;
                note = collectionManager.getNote(currentCollection.getDetails(), note.getId());
                if (note != null) {
                    //noteService.setCurrentNote(note);
                    currentNote = note;
                    syncService.sendSelectionToServer(
                            applicationProvider.get().getCurrentCollection().getId(),
                            note.getId()
                    );

                    if (markdownEditorCtrl != null) {
                        markdownEditorCtrl.showEditor();
                        markdownEditorCtrl.setText(note.getContent());
                        markdownEditorCtrl.setNoteTitle(this);
                    }
                }
            }
        }
    }

    /**
     * Re fetches the notes from the default collection
     * @return list of all fetched notes
     */
    public List<Note> loadNotes(){
        Collection currentCollection = this.getCurrentCollection();
        if(currentCollection != null) {
            return collectionManager.getCollection(currentCollection).getNotes();
        } else {
            return collectionManager.getCollection(configService.getDefaultCollectionDetails()).getNotes();
        }
    }

    /**
     *  Reinitializes collection manager connections so that all content is to-date,
     *  reinitializes the side menu content,
     *  re-searches the list with last used query
     *  and "clicks" the last selected note so that its content is also updated
     */
    public Note refreshView(){
        collectionManager.initializeConnections(configService.getCollectionDetailsList());
        initialize();
        filterNotes(currentQuery);
        int index = loadNotes().indexOf(currentNote);
        if(currentNote != null) {
            if(index != -1) {
                String possiblyUpdatedTitle = loadNotes().get(index).getTitle();
                onClick(possiblyUpdatedTitle);
            } else {
                System.out.println("The note does not exist");
            }

        }
        return currentNote;
    }

    @FXML
    public void createNote(ActionEvent event) {

        try {
            sceneCtrl.switchToCreateNote();
            ResourceBundle resourceBundle = applicationProvider.get().getResourceBundle();
            createNoteCtrl.updateLanguage(resourceBundle);
        } catch (Exception e) {
            e.printStackTrace();
        }
        refreshView();
    }

    public Note getTargetNote(String selectedTitle, Collection currentCollection) {
        return currentCollection.getNotes()
                .stream()
                .filter(note -> note.getTitle().equals(selectedTitle))
                .findFirst()
                .orElse(null);
    }

    @FXML
    public void deleteNote(ActionEvent event) {
        String selectedTitle = listView.getSelectionModel().getSelectedItem();

        if(selectedTitle == null) {
            showAlertError("sideMenuCtrl.selectNoteError");
            return;
        }
        Note selectedNote = null;
        Collection currentCollection = null;
        String selectedValue = applicationProvider.get().getComboBox();
        if (selectedValue.equals("All collections") ) {
            for (Map.Entry<CollectionDetails, Collection> entry : collectionManager.getCollections().entrySet()) {
                Collection collection = entry.getValue();
                selectedNote = getTargetNote(selectedTitle, collection);
                if (selectedNote != null ) {
                    currentCollection = collection;
                    break;
                }
                System.out.println(collection);
            }
        } else {
            currentCollection = this.getCurrentCollection();
            System.out.println(currentCollection.getNotes());
            selectedNote = getTargetNote(selectedTitle, currentCollection);
        }

        if(selectedNote == null) {
            showAlertError("sideMenuCtrl.deleteNoteError");
            return;
        }

        boolean confirmation = showConfirmationDialog();

        if(!confirmation) {
            return;
        }

        listView.getSelectionModel().clearSelection();
        currentCollection.getNotes().remove(selectedNote);
        boolean ok = collectionManager.deleteNoteServer(currentCollection.getDetails() ,selectedNote.getId());
        refreshView();
        markdownEditorCtrl.hideEditor();
        markdownEditorCtrl.emptyNoteTitle();
        if(ok) {
            showAlertFeedback("sideMenuCtrl.noteDeleted");
        } else {
            showAlertError("sideMenuCtrl.deleteNoteError");
        }

    }



    /**
     * Highlights portions of each ListView item that match the given query string.
     *
     * @param query The search term used to find a matching part in ListView.
     */
    private void highlightMatches(String query) {
        // Made use of Ai to find out how I could update the text of the items in ListView
        listView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    if (query == null || query.isEmpty()) {
                        setText(item);
                    } else {
                        TextFlow textFlow = createHighlightedText(item, query);
                        setGraphic(textFlow);
                    }
                }
            }

            private TextFlow createHighlightedText(String item, String query) {
                int startIndex = item.toLowerCase().indexOf(query.toLowerCase());
                if (startIndex == -1) {
                    return new TextFlow(new Text(item));
                }

                Text beforeMatch = new Text(item.substring(0, startIndex));
                Text match = new Text(item.substring(startIndex, startIndex + query.length()));
                Text afterMatch = new Text(item.substring(startIndex + query.length()));

                match.setStyle("-fx-font-weight: bold;");

                return new TextFlow(beforeMatch, match, afterMatch);
            }
        });
    }

    public List<String> extractTitles(List<Note> notes) {
        var titles = new ArrayList<String>();
        for (Note note : notes) {
            titles.add(note.getTitle());
        }
        return titles;
    }

    public void setListView(Collection collection) {
        List<Note> notes = collection.getNotes();
        List<String> titles = extractTitles(notes);
        listView.getItems().setAll(titles);
    }

    public void addListener() {
        if (!_listenersInitialized) {
            _listenersInitialized = true;
            listView.getSelectionModel().selectedItemProperty().addListener(
                    (_, _, newValue) -> {
                        System.out.println(_debugListenres++);
                        if(newValue != null) {
                            onClick(newValue);
                        }
                    });
        }
    }

    public boolean showConfirmationDialog() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        ResourceBundle resourceBundle = applicationProvider.get().getResourceBundle();
        alert.setTitle(resourceBundle.getString("sideMenuCtrl.confirmTitle"));
        alert.setHeaderText(null); // No header text
        alert.setContentText(resourceBundle.getString("sideMenuCtrl.confirmText"));
        ButtonType result = alert.showAndWait().orElse(ButtonType.CANCEL);
        return result == ButtonType.OK;
    }

    public void showAlertError(String text) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        ResourceBundle resourceBundle = applicationProvider.get().getResourceBundle();
        alert.setTitle(resourceBundle.getString("sideMenuCtrl.errorTitle"));
        alert.setHeaderText(null);
        alert.setContentText(resourceBundle.getString(text));
        alert.showAndWait();
    }

    public void showAlertFeedback(String text) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        ResourceBundle resourceBundle = applicationProvider.get().getResourceBundle();
        alert.setTitle(resourceBundle.getString("sideMenuCtrl.feedbackTitle"));
        alert.setHeaderText(null);
        alert.setContentText(resourceBundle.getString(text));
        alert.show();
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), _ -> alert.close()));
        timeline.setCycleCount(1);
        timeline.play();
    }


    public void setListViewAll(List<Note> notes) {
        if (notes == null || notes.isEmpty()) {
            System.out.println("No notes to display.");
            return;
        }
        List<String> titles = extractTitles(notes);
        listView.getItems().setAll(titles);
    }

    public void updateLanguage(ResourceBundle resourceBundle) {
        refreshButton.setText(resourceBundle.getString("refresh.text"));
    }

}
