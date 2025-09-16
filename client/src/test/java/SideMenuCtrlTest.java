import client.services.SyncService;
import commons.CollectionDetails;
import client.scenes.ApplicationShellCtrl;
import client.services.ConfigService;
import client.scenes.MarkdownEditorCtrl;
import client.scenes.SceneController;
import client.scenes.SideMenuCtrl;
import client.services.CollectionManager;
import client.services.NoteService;
import com.google.inject.Provider;
import commons.Note;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.ListView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

import static com.google.inject.Guice.createInjector;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;

public class SideMenuCtrlTest {
    @Mock
    private SideMenuCtrl sideMenuCtrl;

    private TestSideMenuCtrl testSideMenuCtrl;
    private CollectionDetails collectionDetails;
    @InjectMocks
    private SceneController sceneCtrl;
    @InjectMocks
    private MarkdownEditorCtrl markdownEditorCtrl;
    @InjectMocks
    private CollectionManager collectionManager;
    private ListView<String> listView;
    @InjectMocks
    private ConfigService configService;
    @InjectMocks
    private NoteService noteService;
    @InjectMocks
    Provider<ApplicationShellCtrl> applicationProvider;
    @InjectMocks
    private ContextMenu contextMenu;
    @InjectMocks
    private SyncService syncService;

    private Note note1;
    private Note note2;
    private Note note3;

    private List<Note> notes = new ArrayList<>();

    @BeforeEach
    public void setUp() {

        applicationProvider = new Provider<ApplicationShellCtrl>() {
            @Override
            public ApplicationShellCtrl get() {
                return null;
            }
        };
        sideMenuCtrl = new SideMenuCtrl(
                contextMenu,
                sceneCtrl,
                configService ,
                collectionManager,
                markdownEditorCtrl,
                noteService,
                applicationProvider
        );
        note1 = new Note(1, "Note1", "Content1");
        note2 = new Note(2, "Note2", "Content2");
        note3 = new Note(3, "Note3", "Content3");
        notes.add(note1);
        notes.add(note2);

        //redoing some classes for ease of testing
        testSideMenuCtrl = new TestSideMenuCtrl(new TestCollectionManager());
    }

    @Disabled
    @Test
    public void testConstructor() {
        assertNotNull(sideMenuCtrl);
    }


    @Disabled
    @Test
    public void testExtractTitles() {
        var titles = sideMenuCtrl.extractTitles(notes);
        assertEquals(titles.size(), 2);
        assertEquals(titles.get(0), note1.getTitle());
        assertEquals(titles.get(1), note2.getTitle());
    }

    @Disabled
    @Test
    public void refreshNoNoteSelectedTest() {
        assertNull(testSideMenuCtrl.currentNote);
        testSideMenuCtrl.refreshView();
        assertNull(testSideMenuCtrl.currentNote);
    }

    @Disabled
    @Test
    public void titleChangeOnSelectedNoteRefreshTest(){
        testSideMenuCtrl.onClick("Note1",
                testSideMenuCtrl.collectionManager.getCollection(0L).getNotes());
        testSideMenuCtrl.refreshView();
        assertEquals("changed1",
                testSideMenuCtrl.currentNote.getTitle());
    }

    //TODO: filter tests + if filter persists after refreshing

}