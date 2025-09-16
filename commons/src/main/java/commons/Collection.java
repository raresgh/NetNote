package commons;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

import static org.apache.commons.lang3.builder.ToStringStyle.MULTI_LINE_STYLE;

@Entity
public class Collection {

    @Id
    @GeneratedValue(strategy= GenerationType.AUTO)
    private long id;

    private String name;

    @OneToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST}) // Add REMOVE for cascading delete
    @JoinTable(
            name = "collection_notes",
            joinColumns = @JoinColumn(name = "collection_id"),
            inverseJoinColumns = @JoinColumn(name = "notes_id"))
    private List<Note> notes;

    @Transient
    @JsonIgnore
    private CollectionDetails details;

    /**
     * Empty Collection constructor
     */
    @SuppressWarnings("unused")
    public Collection() {
    }

    /**
     * Collection constructor
     * @param name String name of collection
     * @param notes List of notes part of collection
     */
    public Collection(String name, List<Note> notes) {
        this.name = name;
        this.notes = notes;
    }

    public CollectionDetails getDetails() {
        return details;
    }

    public void setDetails(CollectionDetails details) {
        this.details = details;
    }

    /**
     * Getter
     * @return this Collection's id
     */
    public long getId() {
        return id;
    }

    /**
     * Getter
     * @return this Collection's name
     */
    public String getName() {
        return name;
    }

    /**
     * Getter
     * @return this Collection's notes
     */
    public List<Note> getNotes() {
        return notes;
    }

    /**
     * Setter for the name of the collection
     * @param name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Setter for the notes in the collection
     * @param notes
     */
    public void setNotes(List<Note> notes) {
        this.notes = notes;
    }

    /**
     * Equals method
     * @param object object to compare for equality
     * @return true if equal, otherwise false
     */
    @Override
    public boolean equals(Object object) {
        return EqualsBuilder.reflectionEquals(this, object);
    }

    /**
     * Hash method
     * @return generated hash code of Collection
     */
    @Override
    public int hashCode() {
        return HashCodeBuilder.reflectionHashCode(this);
    }

    /**
     * toString method
     * @return String representation of this Collection
     */
    @Override
    public String toString(){
        return ToStringBuilder.reflectionToString(this, MULTI_LINE_STYLE);
    }

    /**
     * This method adds a note to the collection
     * @param note note to be added
     */
    public void addNote(Note note) {
        notes.add(note);
    }

}
