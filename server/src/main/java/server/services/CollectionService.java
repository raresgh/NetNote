package server.services;

import commons.Collection;
import commons.Note;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import server.api.SyncWebSocketHandler;
import server.database.CollectionRepository;
import server.database.NoteRepository;

import java.util.List;

@Service
public class CollectionService {

    private final CollectionRepository collectionRepository;
    private final NoteRepository noteRepository;

    @Autowired
    public CollectionService(CollectionRepository collectionRepository, NoteRepository noteRepository) {
        this.collectionRepository = collectionRepository;
        this.noteRepository = noteRepository;
    }

    public Collection createCollection(Collection collection) {
        if (collection.getName() == null || collection.getName().isEmpty()) {
            throw new IllegalArgumentException("Collection name cannot be null or empty");
        }
        return collectionRepository.save(collection);
    }

    public Collection getCollectionById(Long id) {
        return collectionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Collection not found"));
    }

    public List<Collection> getAllCollections() {
        return collectionRepository.findAll();
    }

    public String updateCollection(long id, Collection newCollection) {
        if (newCollection == null) {
            throw new IllegalArgumentException("The updated collection is invalid.");
        }

        Collection existingCollection = collectionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("The target collection doesn't exist."));

        if (newCollection.getName() != null && !newCollection.getName().isEmpty()) {
            existingCollection.setName(newCollection.getName());
        }

        if (newCollection.getNotes() != null) {
            existingCollection.setNotes(newCollection.getNotes());
        }

        collectionRepository.save(existingCollection);
        return "The collection has been updated.";
    }

    public boolean deleteCollection(long id) {
        if (!collectionRepository.existsById(id)) {
            return false;
        }
        collectionRepository.deleteById(id);
        return true;
    }

    public Note addNoteToCollection(long collectionId, Note note) {
        Collection collection = getCollectionById(collectionId);
        if (note == null || note.getTitle() == null || note.getContent() == null) {
            throw new IllegalArgumentException("Invalid note data");
        }

        boolean duplicateNote = collection.getNotes().stream()
                .anyMatch(existingNote -> existingNote.getTitle().equals(note.getTitle()));

        if (duplicateNote) {
            throw new RuntimeException("A note with this title already exists in the collection");
        }

        noteRepository.save(note);
        collection.getNotes().add(note);
        collectionRepository.save(collection);

        return note;
    }

    public String deleteNoteFromCollection(long collectionId, long noteId) {
        Collection collection = getCollectionById(collectionId);
        Note noteToRemove = collection.getNotes().stream()
                .filter(note -> note.getId() == noteId)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Note not found in the collection"));

        collection.getNotes().remove(noteToRemove);
        collectionRepository.save(collection);
        return "Note has been deleted successfully!";
    }

    public String addExistingNoteToCollection(long collectionId, long noteId) {
        Collection collection = getCollectionById(collectionId);
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new RuntimeException("Note not found"));

        boolean duplicateNote = collection.getNotes().stream()
                .anyMatch(existingNote -> existingNote.getTitle().equals(note.getTitle()));

        if (duplicateNote) {
            throw new RuntimeException("A note with this title already exists in the collection");
        }

        collection.getNotes().add(note);
        collectionRepository.save(collection);
        return "Note has been added successfully!";
    }

    public boolean existsCollection(long id) {
        return collectionRepository.findById(id).isPresent();
    }
}
