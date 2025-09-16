package client.services;

import commons.CollectionDetails;
import commons.Collection;
import commons.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

class TestCollectionManager extends CollectionManager {
    private final Map<CollectionDetails, Collection> testCollections = new ConcurrentHashMap<>();

    public TestCollectionManager(ConfigService configService) {
        super(configService);
        initializeMockData();
    }

    private void initializeMockData() {
        CollectionDetails details1 = new CollectionDetails("http://localhost:8080", 1L);
        CollectionDetails details2 = new CollectionDetails("http://localhost:8080", 2L);

        Collection collection1 = new Collection("TestCollection1", new ArrayList<>(List.of(
                new Note(1L, "TestNote1", "TestContent1"),
                new Note(2L, "TestNote2", "TestContent2")
        )));

        Collection collection2 = new Collection("TestCollection2", new ArrayList<>(List.of(
                new Note(3L, "TestNote3", "TestContent3")
        )));

        testCollections.put(details1, collection1);
        testCollections.put(details2, collection2);
    }

    @Override
    public Collection getCollection(CollectionDetails collection) {
        return testCollections.get(collection);
    }

    @Override
    public List<Collection> getAllCollections(CollectionDetails details) {
        return new ArrayList<>(testCollections.values());
    }

    @Override
    public boolean addNote(CollectionDetails details, Note note) {
        Collection collection = testCollections.get(details);
        if (collection != null) {
            collection.getNotes().add(note);
            return true;
        }
        return false;
    }

    @Override
    public boolean deleteNoteServer(CollectionDetails details, long noteId) {
        Collection collection = testCollections.get(details);
        if (collection != null) {
            collection.getNotes().removeIf(note -> (note.getId() == noteId));
            return true;
        }
        return false;
    }

    @Override
    public boolean updateNote(CollectionDetails details, Note updatedNote) {
        Collection collection = testCollections.get(details);
        if (collection != null) {
            for (Note note : collection.getNotes()) {
                if (note.getId() == updatedNote.getId()) {
                    note.setTitle(updatedNote.getTitle());
                    note.setContent(updatedNote.getContent());
                    return true;
                }
            }
        }
        return false;
    }
}



public class CollectionManagerTest {
    private CollectionManager collectionManager;
    private CollectionDetails collectionDetails1;
    private Note testNote;

    @BeforeEach
    void setUp() {
        client.services.TestConfigService configService = new client.services.TestConfigService("http://localhost:8080", 1L);
        collectionManager = new TestCollectionManager(configService);
        collectionDetails1 = new CollectionDetails("http://localhost:8080", 1L);
        testNote = new Note(4L, "New Note", "This is a test note");
    }

    @Test
    void testInitializeConnections() {
        List<Collection> collections = collectionManager.getAllCollections(collectionDetails1);
        assertNotNull(collections);
        assertEquals(2, collections.size());
    }

    @Test
    void testGetCollection() {
        Collection collection = collectionManager.getCollection(collectionDetails1);
        assertNotNull(collection);
        assertEquals("TestCollection1", collection.getName());
    }

    @Test
    void testGetAllCollections() {
        List<Collection> collections = collectionManager.getAllCollections(collectionDetails1);
        assertNotNull(collections);
        assertEquals(2, collections.size());
    }

    @Test
    void testAddNote() {
        boolean success = collectionManager.addNote(collectionDetails1, testNote);
        assertTrue(success);

        Collection collection = collectionManager.getCollection(collectionDetails1);
        assertNotNull(collection);
        assertEquals(3, collection.getNotes().size());
    }

    @Test
    void testDeleteNote() {
        boolean deleted = collectionManager.deleteNoteServer(collectionDetails1, 1L);
        assertTrue(deleted);

        Collection collection = collectionManager.getCollection(collectionDetails1);
        assertEquals(1, collection.getNotes().size());
    }

    @Test
    void testUpdateNote() {
        Note updatedNote = new Note(1L, "Updated Note", "Updated content");
        boolean updated = collectionManager.updateNote(collectionDetails1, updatedNote);
        assertTrue(updated);

        Collection collection = collectionManager.getCollection(collectionDetails1);
        Note note = collection.getNotes().stream()
                .filter(n -> (n.getId() == 1L))
                .findFirst()
                .orElse(null);

        assertNotNull(note);
        assertEquals("Updated Note", note.getTitle());
        assertEquals("Updated content", note.getContent());
    }

    @Test
    void testGetBaseUrlForCollection() {
        String baseUrl = collectionManager.getBaseUrlForCollection(collectionDetails1);
        assertNotNull(baseUrl);
        assertEquals("http://localhost:8080/api/collections/1", baseUrl);
    }

    @Test
    void testGetBaseUrlForCollectionNotEquals() {
        String baseUrl = collectionManager.getBaseUrlForCollection(collectionDetails1);
        assertNotNull(baseUrl);
        assertNotEquals("http://localhost:8080/api/collections/2", baseUrl);
    }
}
