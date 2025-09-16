import client.Main;
import commons.Collection;
import commons.Note;

import java.util.List;

public class TestSideMenuCtrl {

    public final TestCollectionManager collectionManager;

    public Note currentNote;
    public String currentQuery;

    public List<String> shownNoteTitles;

    public TestSideMenuCtrl(TestCollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    public void initialize(){
        // this really just resets the side menu content but since i'm not doing UI testing rn we can skip this
    }

    public List<Note> loadNotes(){
        Collection c = collectionManager.getCollection(0L);
        return c.getNotes();
    }

    public Note onClick(String title, List<Note> notes) {
        for (Note note : notes) {
            if (note.getTitle().equals(title)) {
                currentNote = note;
                return note;
            }
        }
        return null;
    }

    public Note refreshView(){
        collectionManager.initializeConnections();
        initialize();
        if(currentNote != null) {
            String possiblyUpdatedTitle = loadNotes().get((int)currentNote.getId() - 1).getTitle();
            onClick(possiblyUpdatedTitle, loadNotes());
        }
        return currentNote;
    }
}
