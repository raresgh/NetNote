package client.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import commons.Note;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.client.ClientConfig;

import java.util.List;

@Singleton
public class NoteService {
    private final String baseUrl;
    private Note currentNote;

    @Inject
    public NoteService(ConfigService configService) {
        this.baseUrl = configService.getDefaultCollectionDetails().getServerURL();
    }

    /**
     * Updates a note on the backend.
     *
     * @param note The note to update.
     */
    public void updateNote(Note note) {
        try {
            ClientBuilder.newClient(new ClientConfig())
                    .target(baseUrl)
                    .path("api/notes/" + note.getId())
                    .request(MediaType.APPLICATION_JSON)
                    .put(Entity.entity(note, MediaType.APPLICATION_JSON));
        } catch (Exception e) {
            throw new RuntimeException("Failed to update note: " + e.getMessage());
        }
    }

    /**
     * Fetches a single note by ID.
     *
     * @param id The note ID.
     * @return The fetched note.
     */
    public Note getNote(long id) {
        System.out.println("Fetching a note.");
        try {
            Response response = ClientBuilder.newClient(new ClientConfig())
                    .target(baseUrl)
                    .path("api/notes/" + id)
                    .request(MediaType.APPLICATION_JSON)
                    .get();
            return response.readEntity(Note.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch note: " + e.getMessage());
        }
    }

    /**
     * Fetches all notes.
     *
     * @return A list of all notes.
     */
    public List<Note> getAllNotes() {
        try {
            Response response = ClientBuilder.newClient(new ClientConfig())
                    .target(baseUrl)
                    .path("api/notes")
                    .request(MediaType.APPLICATION_JSON)
                    .get();
            return response.readEntity(new GenericType<List<Note>>() {});
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch notes: " + e.getMessage());
        }
    }

    /**
     * Sets the current note.
     *
     * @param note The note to set as the current note.
     */
    public void setCurrentNote(Note note) {
        this.currentNote = note;
    }

    /**
     * Gets the current note.
     *
     * @return The current note.
     */
    public Note getCurrentNote() {
        return currentNote;
    }
}
