package server.api;

import commons.Collection;
import commons.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import server.services.CollectionService;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

public class CollectionControllerTest {

    @Mock
    private CollectionService collectionService;

    @InjectMocks
    private CollectionController collectionController;

    private Collection testCollection;
    private Note testNote;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        testCollection = new Collection("Test Collection", new ArrayList<>());
        testNote = new Note("Test Note", "Test Content");
    }

    @Test
    public void testConstructor() {
        assertNotNull(collectionController);
    }

    @Test
    public void testAddCollection() {
        when(collectionService.createCollection(testCollection)).thenReturn(testCollection);

        ResponseEntity<Collection> response = collectionController.addCollection(testCollection);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(testCollection, response.getBody());
    }

    @Test
    public void testGetCollectionById() {
        when(collectionService.getCollectionById(1L)).thenReturn(testCollection);

        ResponseEntity<Collection> response = collectionController.getCollectionById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(testCollection, response.getBody());
    }

    @Test
    public void testGetCollectionByIdNotFound() {
        when(collectionService.getCollectionById(1L)).thenThrow(new RuntimeException("Collection not found"));

        ResponseEntity<Collection> response = collectionController.getCollectionById(1L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    public void testGetAllCollections() {
        List<Collection> collections = List.of(testCollection);
        when(collectionService.getAllCollections()).thenReturn(collections);

        ResponseEntity<List<Collection>> response = collectionController.getAllCollections();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(collections, response.getBody());
    }

    @Test
    public void testEditCollection() {
        when(collectionService.updateCollection(1L, testCollection)).thenReturn("The collection has been updated.");

        ResponseEntity<String> response = collectionController.editCollection(1L, testCollection);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("The collection has been updated.", response.getBody());
    }

    @Test
    public void testEditCollectionNotFound() {
        when(collectionService.updateCollection(1L, testCollection)).thenThrow(new RuntimeException("Collection not found"));

        ResponseEntity<String> response = collectionController.editCollection(1L, testCollection);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Collection not found", response.getBody());
    }

    @Test
    public void testDeleteCollection() {
        when(collectionService.deleteCollection(1L)).thenReturn(true);

        ResponseEntity<String> response = collectionController.deleteCollection(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("The collection was deleted successfully!", response.getBody());
    }

    @Test
    public void testDeleteCollectionNotFound() {
        when(collectionService.deleteCollection(1L)).thenReturn(false);

        ResponseEntity<String> response = collectionController.deleteCollection(1L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Collection not found!", response.getBody());
    }

    @Test
    public void testAddNote() {
        when(collectionService.addNoteToCollection(1L, testNote)).thenReturn(testNote);

        ResponseEntity<Note> response = collectionController.addNote(1L, testNote);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(testNote, response.getBody());
    }

    @Test
    public void testAddNoteToNonExistentCollection() {
        when(collectionService.addNoteToCollection(1L, testNote)).thenThrow(new RuntimeException("Collection not found"));

        ResponseEntity<Note> response = collectionController.addNote(1L, testNote);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    public void testAddInvalidNote() {
        when(collectionService.addNoteToCollection(1L, null)).thenThrow(new IllegalArgumentException("Invalid note data"));

        ResponseEntity<Note> response = collectionController.addNote(1L, null);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
