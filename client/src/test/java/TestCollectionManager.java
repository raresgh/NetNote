import commons.Collection;
import commons.Note;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TestCollectionManager {
    private Map<Long, Collection> collectionConnections = new ConcurrentHashMap<>();
    public boolean notesChanged = false;

    public TestCollectionManager() {
        initializeConnections();
    }

    public void initializeConnections(){
        // change notes every initialization (simulate update for refresh)
        if(!notesChanged) {
            Note note1 = new Note(1, "Note1", "Content1");
            Note note2 = new Note(2, "Note2", "Content2");
            Note note3 = new Note(3, "Note3", "Content3");
            Collection c = new Collection("test1", List.of(note1, note2, note3));
            collectionConnections.put(0L, c);
        } else {
            Note note1 = new Note(1, "changed1", "Content1");
            Note note2 = new Note(2, "changed2", "Content2");
            Note note3 = new Note(3, "Note3", "Content3");
            Collection c = new Collection("test1", List.of(note1, note2, note3));
            collectionConnections.put(0L, c);
        }
        notesChanged = !notesChanged;
    }

    public Collection getCollection(Long collectionId) {
       return collectionConnections.get(collectionId);
    }

    public Map<Long, Collection> getCollectionConnections() {
        return collectionConnections;
    }
}
