package commons;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NoteTest {

    @Test
    public void checkConstructor() {
        var p = new Note("Test Note", "Some text");
        assertEquals("Test Note", p.getTitle());
        assertEquals("Some text", p.getContent());
    }

    @Test
    public void equalsHashCode() {
        var a = new Note("Test Note", "Some text");
        var b = new Note("Test Note", "Some text");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void notEqualsHashCode() {
        var a = new Note("Test Note", "Some text");
        var b = new Note("Test Note", "Some other text");
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void hasToString() {
        var actual = new Note("Test Note", "Some text").toString();
        assertTrue(actual.contains(Note.class.getSimpleName()));
        assertTrue(actual.contains("\n"));
        assertTrue(actual.contains("title"));
    }
}
