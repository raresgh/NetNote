package server.api;

import commons.Collection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.dao.EmptyResultDataAccessException;
import server.database.CollectionRepository;
import server.services.CollectionService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

public class CollectionServiceTest {

    @Mock
    private CollectionRepository collectionRepository;

    @InjectMocks
    private CollectionService collectionService;

    private Collection testCollection;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testConstructor() {
        assertNotNull(this.collectionService);
    }

    @Test
    public void testCreateCollection() {
        testCollection = new Collection("Salfetka 5", new ArrayList<>());
        when(collectionRepository.save(testCollection)).thenReturn(testCollection);
        Collection result = collectionService.createCollection(testCollection);
        assertNotNull(result);
        assertEquals(testCollection, result);
    }

    @Test
    public void testCreateCollectionFail() {
        testCollection = new Collection(null, new ArrayList<>());
        when(collectionRepository.save(testCollection)).thenReturn(testCollection);
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            collectionService.createCollection(testCollection);
        });
        assertEquals("Collection name cannot be null or empty", exception.getMessage());
    }

    @Test
    public void testGetCollectionById() {
        testCollection = new Collection("Salfetka 5", new ArrayList<>());
        when(collectionRepository.findById(1L)).thenReturn(Optional.of(testCollection));
        Collection result = collectionService.getCollectionById(1L);
        assertNotNull(result);
        assertEquals(testCollection, result);
    }

    @Test
    public void testGetCollectionByIdNotFound() {
        when(collectionRepository.findById(1L)).thenReturn(Optional.empty());
        Exception exception = assertThrows(RuntimeException.class, () -> {
            collectionService.getCollectionById(1L);
        });
        assertEquals("Collection not found", exception.getMessage());
    }


    @Test
    public void testDeleteCollection() {
        if (collectionRepository.existsById(1L)) {
            boolean res = collectionService.deleteCollection(1L);
            assertTrue(res);
        }
    }

    @Test
    public void testDeleteCollectionNotFound() {
        doThrow(new EmptyResultDataAccessException(1)).when(collectionRepository).deleteById(1L);
        boolean result = collectionService.deleteCollection(1L);
        assertFalse(result);
    }

    @Test
    public void testGetAllCollections() {
        // Mock repository behavior
        List<Collection> collections = Arrays.asList(testCollection, new Collection("Salfetka 5",
                new ArrayList<>()));
        when(collectionRepository.findAll()).thenReturn(collections);
        List<Collection> result = collectionService.getAllCollections();
        assertEquals(2, result.size());
        assertEquals(testCollection, result.getFirst());
    }
}
