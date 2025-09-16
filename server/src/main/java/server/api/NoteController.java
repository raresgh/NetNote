package server.api;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import commons.Collection;
import commons.FileAttachment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import commons.Note;
import org.springframework.web.multipart.MultipartFile;
import server.database.CollectionRepository;
import server.database.FileRepository;
import server.database.NoteRepository;
import server.services.NoteService;

/**
 * Controller class for note related requests.
 */
@RestController
@RequestMapping("/api/notes")
public class NoteController {

    @Autowired
    private final NoteService noteService;

    /**
     * Constructor for the NoteController class.
     *
     * @param noteService the NoteService instance injected into the controller to handle the business logic related to notes.
     */
    @Autowired
    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    /**
     * Method to retrieve all notes in the database.
     * @return List of all notes in the database.
     */
    @GetMapping(path = { "", "/" })
    public List<Note> getAll() {
        return ResponseEntity.ok(noteService.getAllNotes()).getBody();
    }

    /**
     * Method to retrieve a specific note by its ID.
     * @param id the ID of the note that will be retrieved.
     * @return whether the note exists or not.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Note> getById(@PathVariable("id") long id) {
        try {
            Note note = noteService.getNoteById(id);
            return ResponseEntity.ok(note);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /**
     * I'm not sure whether it should be Mapping or RequestBody
     * I asked ChatGPT which was better, and it said to use RequestBody
     * This method is to add a note.
     * @param note This note is the note that is going to be added through this method.
     * @return A String whether the note was added successfully or not.
     */
    @PostMapping(path={"", "/"})
    public ResponseEntity<Note> addNote(@RequestBody Note note) {
        try {
            Note savedNote = noteService.addNote(note);
            return ResponseEntity.ok(savedNote);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    };

    /**
     * This method is for deleting notes. I used AI for the statuses of the ResponseEntities.
     * @param id id of the note that you want to delete.
     * @return A String about whether the note was deleted or not.
     */
    @DeleteMapping({"/{id}"})
    public ResponseEntity<String> deleteNote(@PathVariable long id) {
        try {
            noteService.deleteNote(id);
            return ResponseEntity.ok("The note was deleted successfully.");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * This method edits an already existing note. If the note is not present,
     * it returns the error code of 404 (not found).
     * @param id
     * @param newNote
     * @return
     */
    @PutMapping({"/{id}"})
    public ResponseEntity<String> editNote(@PathVariable long id, @RequestBody Note newNote) {
        try {
            String message = noteService.editNote(id, newNote);
            return ResponseEntity.ok(message);
        } catch (RuntimeException e) { // Map RuntimeException to 404
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }



}