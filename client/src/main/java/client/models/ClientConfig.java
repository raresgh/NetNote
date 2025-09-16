package client.models;

import commons.CollectionDetails;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonSetter;

import java.util.List;

/**
 * Represents the configuration model for a client, consisting of a list of collection details
 * and default collection details. This class provides methods to access and modify the
 * collection configurations.
 */
public class ClientConfig {

    @JsonSetter
    private List<CollectionDetails> collectionDetailsList;

    @JsonSetter
    private CollectionDetails defaultCollectionDetails;

    private String currentLanguage;

    public ClientConfig() {
        collectionDetailsList = List.of();
        defaultCollectionDetails = null;
        currentLanguage = "en";
    }

    /**
     * Getter for collection details list.
     *
     * @return list of collection details
     */
    @JsonGetter
    public List<CollectionDetails> getCollectionDetailsList() {
        return collectionDetailsList;
    }

    /**
     * Setter for collection details list.
     *
     * @param collectionDetailsList list of collection details
     */
    @JsonSetter
    public void setCollectionDetailsList(List<CollectionDetails> collectionDetailsList) {
        this.collectionDetailsList = collectionDetailsList;
    }

    /**
     * Getter for the default collection details.
     *
     * @return default collection details
     */
    @JsonGetter
    public CollectionDetails getDefaultCollectionDetails() {
        return defaultCollectionDetails;
    }

    /**
     * Setter for the default collection details.
     *
     * @param defaultCollectionDetails default collection
     */
    @JsonSetter
    public void setDefaultCollectionDetails(CollectionDetails defaultCollectionDetails) {
        this.defaultCollectionDetails = defaultCollectionDetails;
    }

    public String getCurrentLanguage() {
        return currentLanguage;
    }
    public void setCurrentLanguage(String currentLanguage) {
        this.currentLanguage = currentLanguage;
    }
}