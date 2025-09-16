package commons;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class CollectionDetailsTest {

    @Test
    void testDefaultConstructor() {
        CollectionDetails details = new CollectionDetails();
        assertNull(details.getServerURL());
        assertNull(details.getCollectionId());
    }

    @Test
    void testParameterizedConstructor() {
        String serverURL = "http://example.com";
        Long collectionId = 123L;

        CollectionDetails details = new CollectionDetails(serverURL, collectionId);

        assertEquals(serverURL, details.getServerURL());
        assertEquals(collectionId, details.getCollectionId());
    }

    @Test
    void testSettersAndGetters() {
        CollectionDetails details = new CollectionDetails();

        String serverURL = "http://example.com";
        Long collectionId = 123L;

        details.setServerURL(serverURL);
        details.setCollectionId(collectionId);

        assertEquals(serverURL, details.getServerURL());
        assertEquals(collectionId, details.getCollectionId());
    }

    @Test
    void testEquals() {
        CollectionDetails details1 = new CollectionDetails("http://example.com", 123L);
        CollectionDetails details2 = new CollectionDetails("http://example.com", 123L);
        CollectionDetails details3 = new CollectionDetails("http://another.com", 456L);

        assertEquals(details1, details2);
    }

    @Test
    void testHashCode() {
        CollectionDetails details1 = new CollectionDetails("http://example.com", 123L);
        CollectionDetails details2 = new CollectionDetails("http://example.com", 123L);

        assertEquals(details1.hashCode(), details2.hashCode());
    }

    @Test
    void testToString() {
        String serverURL = "http://example.com";
        Long collectionId = 123L;

        CollectionDetails details = new CollectionDetails(serverURL, collectionId);

        String toStringOutput = details.toString();
        assertTrue(toStringOutput.contains("serverURL=" + serverURL));
        assertTrue(toStringOutput.contains("collectionId=" + collectionId));
    }
}
