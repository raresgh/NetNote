package client.services;

import commons.CollectionDetails;
import commons.Note;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TestConfigService extends ConfigService {
    private final CollectionDetails testCollectionDetails;

    public TestConfigService(String serverURL, Long collectionId) {
        this.testCollectionDetails = new CollectionDetails(serverURL, collectionId);
    }

    @Override
    public CollectionDetails getDefaultCollectionDetails() {
        return testCollectionDetails;
    }
}

class TestNoteService extends NoteService {

    private final List<Note> mockNotes = new ArrayList<>();

    public TestNoteService(ConfigService configService) {
        super(configService);
        mockNotes.add(new Note(1L, "TestNote1", "TestContent1"));
        mockNotes.add(new Note(2L, "TestNote2", "TestContent2"));
    }

    @Override
    public void updateNote(Note note) {
        mockNotes.replaceAll(n -> (n.getId() == note.getId()) ? note : n);
    }

    @Override
    public Note getNote(long id) {
        return mockNotes.stream()
                .filter(note -> (note.getId() == id))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Note> getAllNotes() {
        return new ArrayList<>(mockNotes);
    }
}


public class NoteServiceTest {

    private NoteService noteService;
    private Note testNote;

    @BeforeEach
    void setUp() {
        TestConfigService configService = new TestConfigService("http://localhost:8080", 1L);
        noteService = new TestNoteService(configService);
        testNote = new Note(1L, "TestNote3", "TestContent3");
    }

    @Test
    void testSetCurrentNote() {
        noteService.setCurrentNote(testNote);
        assertEquals(testNote, noteService.getCurrentNote());
    }

    @Test
    void testUpdateNote() {
        noteService.updateNote(testNote);
        Note updatedNote = noteService.getNote(1L);
        assertNotNull(updatedNote);
        assertEquals("TestNote3", updatedNote.getTitle());
        assertEquals("TestContent3", updatedNote.getContent());
    }

    @Test
    void testGetNote() {
        Note fetchedNote = noteService.getNote(1L);
        assertNotNull(fetchedNote);
        assertEquals(1L, fetchedNote.getId());
        assertEquals("TestNote1", fetchedNote.getTitle());
    }

    @Test
    void testGetAllNotes() {
        List<Note> notes = noteService.getAllNotes();
        assertNotNull(notes);
        assertEquals(2, notes.size());
        assertEquals("TestNote1", notes.get(0).getTitle());
        assertEquals("TestNote2", notes.get(1).getTitle());
    }
}
