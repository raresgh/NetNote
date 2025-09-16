package server.api;

import com.google.inject.Inject;
import commons.FileAttachment;
import commons.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import server.database.CollectionRepository;
import server.database.FileRepository;
import server.database.NoteRepository;
import server.services.NoteService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

/**
 * For the use of Mockito I used this site: https://www.vogella.com/tutorials/Mockito/article.html
 * and a bit of ChatGPT for when().thenReturn() as I didn't really understand that part.
 */
public class NoteControllerTest {
    @Mock
    private NoteRepository noteRepository;

    @InjectMocks
    private NoteService noteService;

    @InjectMocks
    private NoteController noteController;

    List<Note> notes1 = new ArrayList<>();
    Note note1;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        noteController = new NoteController(noteService);

        note1 = new Note(1, "Book1Title", "Content of Book1");
        notes1.add(note1);
    }

    @Test
    public void testConstructor() {
        assertNotNull(this.noteController);
    }

    @Test
    public void testGetAll() {
        when(noteRepository.findAll()).thenReturn(notes1);
        assertEquals(notes1, noteController.getAll());
    }

    @Test
    public void testGetById() {
        when(noteRepository.existsById(1L)).thenReturn(true);
        when(noteRepository.existsById(2L)).thenReturn(false);
        when(noteRepository.findById(1L)).thenReturn(Optional.ofNullable(note1));
        ResponseEntity<Note> responseEntity = noteController.getById(1L);
        ResponseEntity<Note> responseEntity1 = noteController.getById(2L);
        assertEquals(responseEntity.getBody(), note1);
        assertEquals(200, responseEntity.getStatusCodeValue());
        assertEquals(400, responseEntity1.getStatusCodeValue());
    }

    @Test
    public void testAddNote() {
        when(noteRepository.save(note1)).thenReturn(note1);
        ResponseEntity<Note> responseEntity = noteController.addNote(note1);
        assertEquals(note1, responseEntity.getBody());
        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        System.out.println(responseEntity);
    }

    @Test
    public void testAddNoteInvalid() {
        Note note2 = new Note(5L, null, "Content of Null Book");
        ResponseEntity<Note> responseEntity = noteController.addNote(note2);
        assertNull(responseEntity.getBody());
        assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
        assertEquals(responseEntity.getStatusCode(), HttpStatus.BAD_REQUEST);
    }

    @Test
    public void testDeleteNote() {
        if (noteRepository.existsById(1L)) {
            ResponseEntity<String> responseEntity = noteController.deleteNote(1L);

            assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
            assertEquals("The note was deleted successfully.", responseEntity.getBody());
        }
    }


    @Test
    public void testDeleteNoteInvalid(){
        when(noteRepository.existsById(2L)).thenReturn(false);
        ResponseEntity<String> responseEntity = noteController.deleteNote(2L);
        assertEquals(HttpStatus.NOT_FOUND, responseEntity.getStatusCode());
        assertEquals("Note not found", responseEntity.getBody());
    }

    @Test
    public void testEditNote() {
        Note note = new Note(2L, "Note Title", "Note Content");
        Note updatedNote = new Note("Pancakes", "I love pancakes!");
        when(noteRepository.existsById(2L)).thenReturn(true);
        when(noteRepository.findById(2L)).thenReturn(Optional.of(note));
        ResponseEntity<String> responseEntity = noteController.editNote(2L, updatedNote);
        assertEquals("The note has been updated.", responseEntity.getBody());
        assertEquals(200, responseEntity.getStatusCode().value());
    }

    @Test
    public void testEditNoteNull() {
        Note note = new Note(2L, "Note Title", "Note Content");
        when(noteRepository.existsById(2L)).thenReturn(true);
        when(noteRepository.findById(2L)).thenReturn(Optional.of(note));
        ResponseEntity<String> responseEntity = noteController.editNote(2L, null);
        assertEquals("The new note is null or does not exist.", responseEntity.getBody());
        assertEquals(404, responseEntity.getStatusCode().value());
    }

    @Test
    public void testEditNoteNotFound() {
        Note updatedNote = new Note("Pancakes", "I love pancakes!");
        when(noteRepository.existsById(2L)).thenReturn(true);
        when(noteRepository.findById(2L)).thenReturn(Optional.empty());
        ResponseEntity<String> responseEntity = noteController.editNote(2L, updatedNote);
        assertEquals("The target note is null or does not exist.", responseEntity.getBody());
        assertEquals(404, responseEntity.getStatusCode().value());
    }
}
