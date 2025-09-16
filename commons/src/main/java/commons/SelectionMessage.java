package commons;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class SelectionMessage {
    private long collectionId;
    private long noteId;

    @JsonCreator
    public SelectionMessage(
            @JsonProperty("collectionId") long collectionId,
            @JsonProperty("noteId") long noteId) {
        this.collectionId = collectionId;
        this.noteId = noteId;
    }

    public long getNoteId() {
        return noteId;
    }

    public void setNoteId(long noteId) {
        this.noteId = noteId;
    }

    public long getCollectionId() {
        return collectionId;
    }

    public void setCollectionId(long collectionId) {
        this.collectionId = collectionId;
    }

}
