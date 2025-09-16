package commons;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import java.lang.String;
import java.util.ArrayList;
import java.util.List;

import static org.apache.commons.lang3.builder.ToStringStyle.MULTI_LINE_STYLE;

@Entity
public class Note {

    @Id
    @GeneratedValue(strategy=GenerationType.AUTO)
    private long id;
    private String title;
    private String content;

    @OneToMany(cascade = CascadeType.ALL)
    @JsonIgnore
    private List<FileAttachment> files = new ArrayList<>();
    public Note() {
    }

    /**
     * Constructor for the Note which also takes in the id as parameter
     * @param id long id of the Note
     * @param title String title of the Note
     * @param content String content of the Note
     */
    public Note(long id, String title, String content) {
        this.id = id;
        this.title = title;
        this.content = content;
    }

    /**
     * Constructor for the Entity
     * @param title String title of the Note
     * @param content String content of the Note
     */
    public Note(String title, String content) {
        this.title = title;
        this.content = content;
    }

    /**
     * Getter
     *
     * @return returns the id of the Note
     */
    public long getId() {
        return id;
    }

    /**
     * Getter
     * @return returns the title of the Note
     */
    public String getTitle() {
        return title;
    }

    /**
     * Getter
     * @return return the content of the Note
     */
    public String getContent() {
        return content;
    }

    public void setTitle(String title){
        this.title = title;
    }

    /**
     * Setter for Content
     * @param content
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * Equals method
     * @param obj object to compare to
     * @return true if objects are equal or false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        return EqualsBuilder.reflectionEquals(this, obj);
    }

    /**
     * Hash method
     * @return the hashcode of the Note object
     */
    @Override
    public int hashCode() {
        return HashCodeBuilder.reflectionHashCode(this);
    }

    /**
     * toString method
     * @return a String representation of the Note object
     */
    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, MULTI_LINE_STYLE);
    }
    public List<FileAttachment> getFiles() {
        return files;
    }
    public void setFiles(List<FileAttachment> files) {
        this.files = files;
    }

}
