import client.services.SyncService;
import commons.CollectionDetails;
import client.services.ConfigService;
import client.scenes.*;
import client.services.CollectionManager;
import client.services.NoteService;
import commons.Collection;
import commons.Note;
import javafx.scene.control.ListView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ApplicationShellCtrlTest {
    @Mock
    private ApplicationShellCtrl shellCtrl;
    @InjectMocks
    private SceneController sceneController;
    @InjectMocks
    private SideMenuCtrl sideMenuCtrl;
    @InjectMocks
    private MarkdownEditorCtrl markdownEditorCtrl;
    @InjectMocks
    private CollectionManager collectionManager;
    @InjectMocks
    private EditCollectionsCtrl editCollectionsCtrl;
    private ListView<String> listView;
    @InjectMocks
    private ConfigService configService;
    @InjectMocks
    private NoteService noteService;
    @InjectMocks
    private SyncService syncService;

    private List<Collection> collections = new ArrayList<>();
    private List<String> titles = new ArrayList<>();
    private List<Note> notes = new ArrayList<>();

    @BeforeEach
    public void setUp() {
        shellCtrl = new ApplicationShellCtrl(sceneController, markdownEditorCtrl, sideMenuCtrl,
                editCollectionsCtrl, collectionManager, configService, noteService, syncService);
        notes.add(new Note("Note1", "Content1"));
        notes.add(new Note("Note2", "Content2"));
        collections.add(new Collection("Collection1",notes));
        collections.add(new Collection("Collection2",notes));
    }

    @Test
    public void testConstructor() {
        assertNotNull(shellCtrl);
    }

    @Test
    public void testGetTitle() {
        titles.add("Note1");
        titles.add("Note2");
        var listOfTitles = shellCtrl.getNames(collections);
        var expected = new ArrayList<String>();
        expected.add("All collections");
        expected.add(collections.get(0).getName());
        expected.add(collections.get(1).getName());
        assertEquals(expected, listOfTitles);
    }

    @Test
    public void testGetCollections() {
        Map<CollectionDetails, Collection> collectionMap = new HashMap<>();
        collectionMap.put(new CollectionDetails("http://localhost:8080/", 1L),collections.get(1));
        collectionMap.put(new CollectionDetails("http://localhost:8080/", 2L),collections.get(0));
        assertEquals(collections, shellCtrl.getCollections(collectionMap));
    }

    @Test
    public void testOnInvalidClick() {
        shellCtrl.onClick("Collection3", collections);
        Collection collection = shellCtrl.getCurrentCollection();
        assertNull(collection);
    }
}