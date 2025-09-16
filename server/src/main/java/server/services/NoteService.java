package server.services;

import commons.Collection;
import commons.Note;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import server.api.SyncWebSocketHandler;
import server.database.CollectionRepository;
import server.database.NoteRepository;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class NoteService {
    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private CollectionRepository collectionRepository;

    public List<Note> getAllNotes() {
        return noteRepository.findAll();
    }

    public Note getNoteById(long id) {
        if (!noteRepository.existsById(id)) {
            throw new IllegalArgumentException("Invalid or non-existent note ID.");
        }

        return noteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Note not found"));
    }

    public Note addNote(Note note) {
        if (note.getTitle() == null || note.getTitle().isEmpty()
            || note.getContent() == null || note.getContent().isEmpty()
        ) {
            throw new IllegalArgumentException("Note title or content is invalid.");
        }

        Note savedNote = noteRepository.save(note);
        SyncWebSocketHandler.updateUsersNote(savedNote);
        return savedNote;
    }

    public void deleteNote(long id) {
        if (!noteRepository.existsById(id)) {
            throw new RuntimeException("Note not found");
        }

        List<Collection> collections = collectionRepository.findAll();
        for (Collection collection : collections) {
            collection.getNotes().removeIf(note -> note.getId() == id);
            collectionRepository.save(collection);
            SyncWebSocketHandler.updateUsersCollection(collection);
        }

        noteRepository.deleteById(id);
    }

    public String editNote(long id, Note newNote) {
        if (newNote == null) {
            throw new RuntimeException("The new note is null or does not exist.");
        }

        var noteContent = URLDecoder.decode(newNote.getContent(), StandardCharsets.UTF_8);
        var existingNote = noteRepository.findById(id);

        if (existingNote.isPresent()) {
            Note note = existingNote.get();

            if (newNote.getTitle() != null && !newNote.getTitle().isEmpty()) {
                note.setTitle(newNote.getTitle());
            }
            if (noteContent != null) {
                note.setContent(noteContent);
            }

            noteRepository.save(note);
            SyncWebSocketHandler.updateUsersNote(note);
            return "The note has been updated.";
        }

        throw new RuntimeException("The target note is null or does not exist.");
    }

}
