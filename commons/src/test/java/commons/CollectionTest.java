package commons;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class CollectionTest {

    public List<Note> noteList;

    @BeforeEach
    public void setup(){
        noteList = new ArrayList<>();
        Note note1 = new Note("some", "note");
        Note note2 = new Note("some", "other note");
        noteList.add(note1);
        noteList.add(note2);
    }

    @Test
    public void constructorTest(){
        Collection collection = new Collection("yeah", noteList);
        assertEquals("yeah", collection.getName(), "names should match");
        Note noteEx = new Note("some", "note");
        Note noteEx2 = new Note("some", "other note");
        assertEquals(List.of(noteEx, noteEx2), collection.getNotes(),
                "note lists should be equal");
    }

    @Test
    public void hashCodeEqualTest(){
        Collection col1 = new Collection("name", noteList);
        Collection col2 = new Collection("name", noteList);
        assertEquals(col1.hashCode(), col2.hashCode());
    }

    @Test
    public void hashCodeNotEqualsTest(){
        Collection col1 = new Collection("name something", noteList);
        Collection col2 = new Collection("name other", noteList);
        assertNotEquals(col1.hashCode(), col2.hashCode());
    }

    @Test
    public void equalsTrueTest(){
        Collection col1 = new Collection("name", noteList);
        Collection col2 = new Collection("name", noteList);
        assertEquals(col1, col2);
    }

    @Test
    public void equalsFalseTest(){
        Collection col1 = new Collection("name something", noteList);
        Collection col2 = new Collection("name other", noteList);
        assertNotEquals(col1, col2);
    }

    @Test
    public void addNoteTest() {
        Collection col1 = new Collection("Colectie", noteList);
        Collection col2 = new Collection("Colectie", noteList);
        col1.getNotes().add(new Note("Notita","continut"));
        col2.addNote(new Note("Notita","continut"));
        assertEquals(col1, col2);
    }

    @Test
    public void addNoteTest2() {
        List<Note> notes1 = new ArrayList<>();
        notes1.add(new Note("Title","Content"));
        List<Note> notes2 = new ArrayList<>();
        notes2.add(new Note("Title","Content"));
        Collection col1 = new Collection("Colectie",notes1);
        Collection col2 = new Collection("Colectie", notes2);
        col2.addNote(new Note("Notita","continut"));
        col2.addNote(new Note("cel","mai"));
        col2.addNote(new Note("inutil","test"));
        col2.addNote(new Note("dar","vreau"));
        col2.addNote(new Note("sa fiu","sigur"));
        col2.addNote(new Note("ca am","linii"));

        assertNotEquals(col1, col2);
    }
}
