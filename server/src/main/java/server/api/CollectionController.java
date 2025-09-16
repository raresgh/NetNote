package server.api;

import commons.Collection;
import commons.Note;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import server.database.CollectionRepository;
import server.database.NoteRepository;
import server.services.CollectionService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("api/collections")
public class CollectionController {

    private final CollectionService collectionService;

    @Autowired
    public CollectionController(CollectionService collectionService) {
        this.collectionService = collectionService;
    }

    @PostMapping("/")
    public ResponseEntity<Collection> addCollection(@RequestBody Collection collection) {
        try {
            Collection savedCollection = collectionService.createCollection(collection);
            return ResponseEntity.ok(savedCollection);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Collection> getCollectionById(@PathVariable Long id) {
        try {
            Collection collection = collectionService.getCollectionById(id);
            return ResponseEntity.ok(collection);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @GetMapping(path = {"", "/"})
    public ResponseEntity<List<Collection>> getAllCollections() {
        List<Collection> collections = collectionService.getAllCollections();
        return ResponseEntity.ok(collections);
    }

    @PostMapping("/edit/{id}")
    public ResponseEntity<String> editCollection(@PathVariable long id, @RequestBody Collection newCollection) {
        try {
            String response = collectionService.updateCollection(id, newCollection);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCollection(@PathVariable long id) {
        try {
            boolean deleted = collectionService.deleteCollection(id);
            if (deleted) {
                return ResponseEntity.ok("The collection was deleted successfully!");
            }
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Collection not found!");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PostMapping("/{id}")
    public ResponseEntity<Note> addNote(@PathVariable long id, @RequestBody Note note) {
        try {
            Note addedNote = collectionService.addNoteToCollection(id, note);
            return ResponseEntity.ok(addedNote);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @DeleteMapping("/{collectionId}/notes/{noteId}")
    public ResponseEntity<String> deleteNoteFromCollection(@PathVariable long collectionId, @PathVariable long noteId) {
        try {
            String response = collectionService.deleteNoteFromCollection(collectionId, noteId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @PostMapping("/{collectionId}/notes/{noteId}")
    public ResponseEntity<String> addNoteToCollection(@PathVariable long collectionId, @PathVariable long noteId) {
        try {
            String response = collectionService.addExistingNoteToCollection(collectionId, noteId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }
}
