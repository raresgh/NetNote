package commons;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonSetter;

import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import static org.apache.commons.lang3.builder.ToStringStyle.MULTI_LINE_STYLE;


public class CollectionDetails {
    private String serverURL;
    private Long collectionId;

    public CollectionDetails(String serverURL, Long collectionId)
    {
        this.serverURL = serverURL;
        this.collectionId = collectionId;
    }

    public CollectionDetails() {

    }
    /**
     * Getter
     * @return this collection's server URL
     */
    @JsonGetter
    public String getServerURL()
    {
        return serverURL;
    }

    /**
     * Getter
     * @return the collectionName
     */
    @JsonGetter
    public Long getCollectionId()
    {
        return collectionId;
    }

    /**
     * Equals method
     * @param object to be compared for equality
     * @return true if the Objects are equal, otherwise return false
     */
    @Override
    public boolean equals(Object object)
    {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        CollectionDetails that = (CollectionDetails) object;
        return this.serverURL.equals(that.serverURL)
                && this.collectionId.equals(that.collectionId);
    }

    /**
     * HashCode
     * @return a HashCode for a given CollectionDetails Object
     */
    @Override
    public int hashCode()
    {
        return HashCodeBuilder.reflectionHashCode(this);
    }

    /**
     * Setter
     * @param collectionId
     */
    @JsonSetter
    public void setCollectionId(Long collectionId)
    {
        this.collectionId = collectionId;
    }

    /**
     * Setter
     * @param serverURL
     */
    @JsonSetter
    public void setServerURL(String serverURL)
    {
        this.serverURL = serverURL;
    }

    /**
     * toString method
     * @return a readable version of the Object as a String
     */
    @Override
    public String toString()
    {
        return ToStringBuilder.reflectionToString(this, MULTI_LINE_STYLE);
    }
}
