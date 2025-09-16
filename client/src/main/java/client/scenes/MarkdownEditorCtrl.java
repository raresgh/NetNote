package client.scenes;

import commons.CollectionDetails;
import client.services.ConfigService;
import client.services.CollectionManager;
import client.services.FileService;
import client.services.NoteService;
import com.google.inject.Inject;
import com.google.inject.Provider;
import commons.Collection;
import commons.FileAttachment;
import javafx.animation.Timeline;
import javafx.concurrent.Task;
import javafx.concurrent.Worker;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.text.Text;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.FileChooser;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;

import commons.Note;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Controller class for the Markdown Editor.
 * Handles the interaction between the Markdown editor (TextArea) and the live preview (WebView).
 */
public class MarkdownEditorCtrl {
    private static boolean _listener1 = false;
    private static boolean _listener2 = false;
    private static boolean _javaScriptLoaded = false;
    private static final Pattern NOTE_LINK_PATTERN = Pattern.compile("\\[\\[(.*?)\\]\\]");
    private static final Pattern TAG_PATTERN = Pattern.compile("#(\\w+)");
    @FXML
    public Text addFile;

    @FXML
    private TextArea markdownEditor;

    @FXML
    private WebView preview;

    @FXML
    private Button listOfCollections;

    @FXML
    private Text noteTitle;

    @FXML
    private Button changeTitle;

    @FXML
    private Parent editorView;

    @FXML
    private Button addFileButton;

    private final Parser parser;
    private final HtmlRenderer renderer;
    private final ConfigService configService;
    private final NoteService noteService;
    private final CollectionManager collectionManager;
    private Provider<SideMenuCtrl> sideMenuCtrlProvider;
    private Provider<ApplicationShellCtrl> applicationShellCtrlProvider;
    private FileService fileService;
    private Timeline timeline;
    private FileAttachment currentFileAttachment;
    /**
     * Constructor initializes the Markdown parser and renderer.
     */
    @Inject
    public MarkdownEditorCtrl(
            ConfigService configService,
            NoteService noteService,
            CollectionManager collectionManager,
            Provider<SideMenuCtrl> sideMenuCtrlProvider,
            Provider<ApplicationShellCtrl> applicationShellCtrlProvider,
            FileService fileService
    ) {
        this.parser = Parser.builder().build();
        this.renderer = HtmlRenderer.builder().build();
        this.configService = configService;
        this.noteService = noteService;
        this.collectionManager = collectionManager;
        this.sideMenuCtrlProvider = sideMenuCtrlProvider;
        this.applicationShellCtrlProvider = applicationShellCtrlProvider;
        this.fileService = fileService;
    }


    public void updateLanguage(ResourceBundle resourceBundle) {

        markdownEditor.setPromptText(resourceBundle.getString("markdownEditor.promptText"));
        listOfCollections.setText(resourceBundle.getString("button.listOfCollections"));
        addFile.setText(resourceBundle.getString("addFile"));
    }

    public void initialize() {
        if (!_listener1) {
            _listener1 = true;
            markdownEditor.textProperty().addListener((_, _, newText) -> {
                updatePreview(newText);
                preview.getEngine().setUserStyleSheetLocation(getClass().getClassLoader().getResource("client/scenes/styles.css").toString());
            });
        }
        if (!_listener2) {
            _listener2 = true;
            markdownEditor.textProperty().addListener((_, _, newText) -> {
                Note currentNote = sideMenuCtrlProvider.get().getCurrentNote();
                if (currentNote != null) {
                    Note note = new Note(currentNote.getId(), currentNote.getTitle(), newText == null ? "" : newText);
                    //noteService.setCurrentNote(note);
                    //noteService.updateNote(note);
                    collectionManager.updateNote(sideMenuCtrlProvider.get().getCurrentCollection().getDetails(), note);
                }
            });
        }
        changeTitle.setOnAction((ActionEvent event) -> {
            SideMenuCtrl sideMenuCtrl = sideMenuCtrlProvider.get();
            String selectedTitle = sideMenuCtrl.getListView().getSelectionModel().getSelectedItem();
            if (selectedTitle != null) {
                sideMenuCtrl.promptRename(selectedTitle);
            }
        });
        listOfCollections.setOnMouseClicked(event -> {
            if (noteTitle != null && !noteTitle.getText().isEmpty()) {
                openPopup();
            }
        });
        listOfCollections.setOnKeyPressed(event -> {
            if (event.isControlDown() && event.getCode() == KeyCode.ENTER) {
                if (noteTitle != null && !noteTitle.getText().isEmpty()) {
                    openPopup();
                }
            }
        });
        editorView.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if(event.isControlDown() && event.getCode() == KeyCode.N) {
                sideMenuCtrlProvider.get().createNoteButtonFocus();
            }
            if(event.getCode() == KeyCode.ESCAPE) {
                applicationShellCtrlProvider.get().searchBarFocus();
            }
        });
        markdownEditor.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if(event.isControlDown() && event.getCode() == KeyCode.TAB) {
                sideMenuCtrlProvider.get().tagsButtonFocus();
            }
        });

        ImageView image = new ImageView(new Image("client/images/pencil_icon.png"));
        image.setFitHeight(20);
        image.setFitWidth(20);
        changeTitle.setGraphic(image);
    }

    public void markdownEditorFocus() {
        markdownEditor.requestFocus();
    }

    public List<Collection> getCollections(Map<CollectionDetails, Collection> allCollections) {
        List<Collection> collections = new ArrayList<>();
        for (Map.Entry<CollectionDetails, Collection> entry : allCollections.entrySet()) {
            collections.add(entry.getValue());
        }
        return collections;
    }

    private void openPopup() {
        Map<CollectionDetails, Collection> allCollections = collectionManager.getCollections();
        List<Collection> list = getCollections(allCollections);
        List<String> collectionNames = new ArrayList<>();
        for (Collection collection : list) {
            collectionNames.add(collection.getName());
        }
        ChoiceDialog<String> dialog = new ChoiceDialog<>(collectionNames.getFirst(), collectionNames);
        ResourceBundle resourceBundle = applicationShellCtrlProvider.get().getResourceBundle();
        dialog.setTitle(resourceBundle.getString("dialog.selectCollection.title"));
        dialog.setHeaderText(null);
        dialog.setContentText(resourceBundle.getString("dialog.selectCollection.content"));

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(this::handleChangeCollection);
    }

    public void handleChangeCollection(String selectedCollection) {
        boolean ok = false;
        SideMenuCtrl sideMenuCtrl = sideMenuCtrlProvider.get();
        ApplicationShellCtrl applicationShellCtrl = applicationShellCtrlProvider.get();
        if (selectedCollection != null && !selectedCollection.isEmpty()) {
            Map<CollectionDetails, Collection> allCollections = collectionManager.getCollections();
            List<Collection> collections = getCollections(allCollections);
            for (Collection collection : collections) {
                if (selectedCollection.equals(collection.getName())) {
                    Collection currentCollection = applicationShellCtrl.getCurrentCollection();
                    if (currentCollection == null) {
                        currentCollection = collectionManager.getCollection(configService.getDefaultCollectionDetails());
                    }
                    try {
                        String selectedTitle = sideMenuCtrl.getListView().getSelectionModel().getSelectedItem();
                        String selectedValue = applicationShellCtrl.getComboBox();

                        for (Map.Entry<CollectionDetails, Collection> entry : collectionManager.getCollections().entrySet()) {
                            Collection collection1 = entry.getValue();
                            Note selectedNote = sideMenuCtrl.getTargetNote(selectedTitle, collection1);
                            if (selectedNote != null) {
                                currentCollection = collection1;
                                break;
                            }
                            System.out.println(collection1);
                        }

                        System.out.println(currentCollection);
                        ok = collectionManager.changeCollection(sideMenuCtrl.getCurrentNote(), currentCollection, collection);
                        System.out.println("I reached this line!");
                    } catch (RuntimeException e) {
                        System.out.println(e.getMessage());
                        sideMenuCtrl.showAlertError("sideMenuCtrl.error");
                    }

                    sideMenuCtrl.refreshView();
                }
            }
        }
        if (ok) {
            sideMenuCtrl.showAlertFeedback("sideMenuCtrl.success");
        } else {
            sideMenuCtrl.showAlertError("sideMenuCtrl.fail");
        }
    }

    private void renameTitle(String selectedTitle) {
        Note currentNote = sideMenuCtrlProvider.get().getCurrentNote();
        //currentNote.setTitle(selectedTitle);
        collectionManager.updateNote(configService.getDefaultCollectionDetails(), currentNote);
        sideMenuCtrlProvider.get().refreshView();
    }

    public void setNoteTitle(SideMenuCtrl sideMenuCtrl) {
        Note note = sideMenuCtrl.getCurrentNote();
        if (note != null) {
            setNoteTitle(note.getTitle());
        } else {
            ResourceBundle resourceBundle = applicationShellCtrlProvider.get().getResourceBundle();
            setNoteTitle(resourceBundle.getString("noteTitle.notSelected"));
        }
    }

    public String getCurrentContent() {
        return markdownEditor.getText();
    }

    public void setNoteTitle(String noteTitle) {
        this.noteTitle.setText(noteTitle);
    }

    private void updatePreview(String markdownText) {
        Task<String> task = new Task<>() {
            @Override
            protected String call() {
                Node document = parser.parse(markdownText);
                String html = renderer.render(document);

                Matcher matcher = NOTE_LINK_PATTERN.matcher(html);
                StringBuffer sb = new StringBuffer();
                while (matcher.find()) {
                    String noteTitle = matcher.group(1);
                    boolean noteExists = doesNoteExist(noteTitle);

                    String replacement = noteExists ?
                            "<a href=\"#\" class=\"note-link\" data-note=\"" + noteTitle + "\">" + noteTitle + "</a>" :
                            "<a href=\"#\" class=\"note-link missing-note\" style=\"color: red; text-decoration: underline;\" data-note=\"" + noteTitle + "\">" + noteTitle + "</a>";

                    matcher.appendReplacement(sb, replacement);
                }
                matcher.appendTail(sb);

                String processedHtml = sb.toString();
                processedHtml = TAG_PATTERN.matcher(processedHtml).replaceAll("<a href=\"#\" class=\"tag-link\" data-tag=\"$1\">#$1</a>");

                return processedHtml;
            }
        };

        task.setOnSucceeded(event -> {
            String html = task.getValue();
            WebEngine webEngine = preview.getEngine();
            webEngine.loadContent(html);

            webEngine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
                if (newState == Worker.State.SUCCEEDED) {
                    executeJavaScript(webEngine);
                }
            });
        });

        task.setOnFailed(event -> {
            Throwable error = task.getException();
            System.err.println("Failed to update preview: " + error.getMessage());
        });

        new Thread(task).start();
    }

    private boolean doesNoteExist(String noteTitle) {
        SideMenuCtrl sideMenuCtrl = sideMenuCtrlProvider.get();
        List<Note> notes = sideMenuCtrl.loadNotes();

        return notes.stream().anyMatch((note) -> note.getTitle().equals(noteTitle));
    }

    private void executeJavaScript(WebEngine webEngine) {
        webEngine.executeScript("""
        if (!window.noteLinkListenersAdded) {
            window.noteLinkListenersAdded = true;
            document.body.addEventListener('click', function(e) {
                        if (e.target && e.target.classList.contains('note-link')) {
                            const noteTitle = e.target.getAttribute('data-note');
                            window.alert('note:' + noteTitle);
                        }
                        if (e.target && e.target.classList.contains('tag-link')) {
                            const tag = e.target.getAttribute('data-tag');
                            window.alert('tag:' + tag);
                        }
                    });
            window.noteLinkListenersAdded = true;
        }
    """);

        if (!_javaScriptLoaded) {
            _javaScriptLoaded = true;
            webEngine.setOnAlert(event -> {
                String data = event.getData();
                if (data.startsWith("tag:")) {
                    String tag = data.substring(4);
                    filterNotesByTag(tag);
                } else if (data.startsWith("note:")) {
                    String noteTitle = data.substring(5);
                    openNoteByTitle(noteTitle);
                }
            });
        }
    }

    private void filterNotesByTag(String tag) {
        System.out.println("Filtering by tag: " + tag);
        List<Note> notes = collectionManager
                .fetchCollection(sideMenuCtrlProvider.get().getCurrentCollection().getDetails())
                .getNotes();
        sideMenuCtrlProvider.get().filterNotesByTag(tag, notes);
    }

    private void openNoteByTitle(String title) {
        SideMenuCtrl sideMenuCtrl = sideMenuCtrlProvider.get();
        sideMenuCtrl.getListView().getSelectionModel().clearSelection();
        sideMenuCtrl.getListView().getSelectionModel().select(title);
    }

    /**
     * Returns the editor view for embedding into larger layouts.
     *
     * @return the Parent node of the editor view.
     */
    public Parent getEditorView() {
        return editorView;
    }

    /**
     * This method sets the MarkdownEditor to the String passed as parameter
     *
     * @param markdownText String that the markdownEditor is going to show
     */
    public void setText(String markdownText) {
        markdownEditor.setText(markdownText);
    }

    public void clear() {
        markdownEditor.clear();
    }

    public void hideEditor() {
        WebEngine webEngine = preview.getEngine();
        webEngine.loadContent("");
        markdownEditor.setVisible(false);
    }

    public void showEditor() {
        markdownEditor.setVisible(true);
    }

    public void emptyNoteTitle() {
        noteTitle.setText("");
    }

    public void addFileToNote(ActionEvent actionEvent) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select a File to Upload");

        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("All Files", "*.*"));

        File selectedFile = fileChooser.showOpenDialog(null);

        if (selectedFile != null) {
            Note currentNote = sideMenuCtrlProvider.get().getCurrentNote();
            boolean ok = fileService.uploadFile(currentNote, selectedFile);

            if(ok) {
                sideMenuCtrlProvider.get().showAlertFeedback("sideMenuCtrl.successFile");
                String s = URLEncoder.encode(selectedFile.getName(), StandardCharsets.UTF_8);
                String encodedFileName = s.replace("+", "%20");
                String url = fileService.getBaseUrl() + "api/notes/" + currentNote.getId() + "/files/" + encodedFileName;
                String markdownLink = String.format("![%s](%s)", selectedFile.getName(), url);
                markdownLink += " " + String.format("[download](%s)", url + "/download");
                insertMarkdownLink(markdownLink);
            } else {
                sideMenuCtrlProvider.get().showAlertError("sideMenuCtrl.error");
            }
        } else {
           sideMenuCtrlProvider.get().showAlertError("sideMenuCtrl.noneSelected");
        }
    }

    private void insertMarkdownLink(String markdownLink) {
        int caretPosition = markdownEditor.getCaretPosition();
        String currentText = markdownEditor.getText();

        String updatedText = currentText.substring(0, caretPosition) +
                markdownLink +
                currentText.substring(caretPosition);

        markdownEditor.setText(updatedText);
        markdownEditor.positionCaret(caretPosition + markdownLink.length());
    }

}
