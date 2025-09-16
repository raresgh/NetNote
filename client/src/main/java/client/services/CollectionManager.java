package client.services;

import commons.CollectionDetails;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import commons.Collection;
import commons.Note;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.client.ClientConfig;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Singleton
public class CollectionManager {
    private Map<CollectionDetails, Collection> collectionConnections = new ConcurrentHashMap<>();
    private ConfigService configService;

    @Inject
    public CollectionManager(ConfigService configService) {
        this.configService = configService;
    }

    public void initializeConnections(List<CollectionDetails> collections)   {
        var emptyCollectionMap = new ConcurrentHashMap<CollectionDetails, Collection>();
        for (var details : collections) {
            WebTarget target = ClientBuilder.newClient(new ClientConfig())
                    .target(details.getServerURL() + "api/collections" + "/" + details.getCollectionId());
            Response response = target.request(MediaType.APPLICATION_JSON).get();
            int statusCode = response.getStatus();

            if(statusCode >= 200 && statusCode < 300) {
                ObjectMapper om = new ObjectMapper();
                try {
                    Collection c = om.readValue(response.readEntity(String.class), Collection.class);

                    c.setDetails(details);

                    emptyCollectionMap.put(details, c);
                } catch (JsonProcessingException jsonEx) {
                    jsonEx.printStackTrace();
                    System.err.println("Something went wrong went reading collection object :(");
                }
            } else if(statusCode == 404){
                //this probably doesn't need to notify the user assuming
                //the collection was deleted by them on another client
                System.err.println("Collection not found. Status code: " + statusCode);
                configService.removeCollectionFromConfig(details);
            } else {
                System.out.println("Something weird went wrong. Status code: " + statusCode);
                //TODO: pop-up windows so user sees what happened (part of accessibility requirements i think)
            }
        }
        collectionConnections = emptyCollectionMap;
    }


    // TODO: The following methods are just placeholders at the moment, implement more convenient ones.
    /**
     * Getter for collection from currently connected collections
     * @param collection details which include the collection's id
     * @return collection with respective id
     */
    public Collection getCollection(CollectionDetails collection) {
        if(!configService.getCollectionDetailsList().contains(collection)) {
            throw new IllegalArgumentException("Collection not found.");
        } else
            return collectionConnections.get(collection);
    }

    public Collection getCollection(Collection collection) {
        Collection c = collectionConnections.values().stream()
                .filter(x -> x.getName().equals(collection.getName()) && x.getId()==collection.getId()).findFirst().orElse(null);
        if(c == null) {
            throw new IllegalArgumentException("Collection not found.");
        }
        return c;
    }

    public List<Collection> getAllCollections(CollectionDetails details) {
        try {
            Response response = ClientBuilder.newClient(new ClientConfig())
                    .target(details.getServerURL())
                    .path("api/collections")
                    .request(MediaType.APPLICATION_JSON)
                    .get();

            if (response.getStatus() == 200) {
                var cols = response.readEntity(new GenericType<List<Collection>>() {});
                cols.forEach(col -> col.setDetails(details));
                return cols;
            } else {
                throw new RuntimeException("Failed to fetch collections. HTTP Status: " + response.getStatus());
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error fetching collections from the server.");
        }
    }

    public CollectionDetails getCollectionDetails(Collection collection) {
        if(!collectionConnections.containsValue(collection)){
            throw new IllegalArgumentException("Collection not found.");
        }
        for(Map.Entry<CollectionDetails, Collection> entry : collectionConnections.entrySet()) {
            if(entry.getValue().equals(collection)) {
                return entry.getKey();
            }
        }
        return null;
    }

    public Map<CollectionDetails, Collection> getCollections() {
        return collectionConnections;
    }

    public boolean addNote(CollectionDetails details, Note note) {
        String baseUrl = details.getServerURL() + "/api/notes";

        Response response = ClientBuilder.newClient(new ClientConfig())
                .target(details.getServerURL())
                .path("api/collections/" + details.getCollectionId())
                .queryParam("collectionId", details.getCollectionId())
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(note, MediaType.APPLICATION_JSON));

        if (response.getStatus() == 409) {
            throw new RuntimeException("Note already exists in collection, give it another name!");
        }

        if(response.getStatus() == 200) {
            return true;
        } else {
            return false;
        }
    }

    public boolean deleteNoteServer(CollectionDetails details, long noteId) {
        String baseUrl = details.getServerURL() + "api/notes/" + noteId;

        Response response = ClientBuilder.newClient(new ClientConfig())
                .target(baseUrl)
                .request(MediaType.APPLICATION_JSON)
                .delete();

        System.out.println(baseUrl);
        System.out.printf(response.toString());

        if(response.getStatus() != 200){
            return false;
        } else {
            return true;
        }

    }

    public boolean updateNote(CollectionDetails details ,Note noteToRename) {
        String url = details.getServerURL() + "api/notes/" + noteToRename.getId();
        Response response = ClientBuilder.newClient(new ClientConfig())
                .target(url)
                .request(MediaType.APPLICATION_JSON)
                .put(Entity.entity(noteToRename, MediaType.APPLICATION_JSON));

        if(response.getStatus() == 200) {
            return true;
        } else {
            return false;
        }
    }

    public boolean changeCollection(Note note, Collection currentCollection, Collection collection) {
        String baseUrlDelete = getCollectionDetails(currentCollection).getServerURL();
        //This is for deleting the note from a collection

        for (Note existingNote : collection.getNotes()) {
            if (existingNote.getTitle().equalsIgnoreCase(note.getTitle())) {
                throw new RuntimeException("A note with the title '" + note.getTitle() +
                        "' already exists in the target collection.");
            }
        }

        String deleteUrl = baseUrlDelete + "api/collections/" + currentCollection.getId() + "/notes/" + note.getId();
        Response response = ClientBuilder.newClient(new ClientConfig())
                .target(deleteUrl)
                .request(MediaType.APPLICATION_JSON)
                .delete();
        System.out.println(deleteUrl);
        System.out.println("Message for deletion" + response.toString());
        if (response.getStatus() == 200) {
            System.out.println("Note deleted successfully.");
        } else {
            System.out.println("Failed to delete the note: ");
        }
        System.out.println("Print something");
        String baseUrlAdd = getCollectionDetails(collection).getServerURL();
        //This is for adding the note to a collection
        String addUrl = baseUrlAdd + "api/collections/" + collection.getId() + "/notes/" + note.getId();
        Response response1 = ClientBuilder.newClient(new ClientConfig())
                .target(addUrl)
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(note, MediaType.APPLICATION_JSON));
//        Response response1 = ClientBuilder.newClient(new ClientConfig())
//                .target("http://localhost:8080/")
//                .path("api/collections/" + collection.getId())
//                .queryParam("collectionId", collection.getId())
//                .request(MediaType.APPLICATION_JSON)
//                .post(Entity.entity(note, MediaType.APPLICATION_JSON));
//        System.out.println(addUrl);
        System.out.println(response1.toString());
        if (response1.getStatus() == 200) {
            System.out.println("Note added successfully.");
            return true;
        } else {
            System.out.println("Failed to add the note.");
            return false;
        }

    }

    public Response addCollection(String serverUrl, Collection collection) {
        Response r = ClientBuilder.newClient(new ClientConfig())
                .target(serverUrl + "api/collections/")
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(collection, MediaType.APPLICATION_JSON));
        return r;
    }

    public Response editCollection(CollectionDetails details, Collection collection) {
        Response r = ClientBuilder.newClient(new ClientConfig())
                .target(details.getServerURL() + "api/collections/edit/" + details.getCollectionId())
                .request(MediaType.APPLICATION_JSON)
                .post(Entity.entity(collection, MediaType.APPLICATION_JSON));
        return r;
    }

    public String getBaseUrlForCollection(CollectionDetails collection) {
        return collection.getServerURL() + "/api/collections/" + collection.getCollectionId();
    }

    public Response checkCollectionStatus(String serverURL, Long collectionId) {
        return ClientBuilder.newClient(
                            new ClientConfig().property("jersey.config.client.connectTimeout", 2000))
                    .target(serverURL + "api/collections/" + collectionId.toString())
                    .request(MediaType.APPLICATION_JSON)
                    .get();
    }

    public boolean pingServer(String serverURL) {
        try {
            Response r = ClientBuilder.newClient(
                            new ClientConfig().property("jersey.config.client.connectTimeout", 2000))
                    .target(serverURL + "api/collections/")
                    .request(MediaType.APPLICATION_JSON)
                    .get();
            return r.getStatus() == 200;
        } catch (ProcessingException | NumberFormatException e) {
            return false;
        }
    }

    public boolean checkUniqueName(String serverURL, String collectionName) {
        for(Map.Entry<CollectionDetails, Collection> entry : collectionConnections.entrySet()){
            if(entry.getKey().getServerURL().equals(serverURL) && entry.getValue().getName().equals(collectionName)){
                return false;
            }
        }
        return true;
    }

    public void updateLocalNote(CollectionDetails details, Note note) {
        var currentNotes = collectionConnections.get(details).getNotes();

        for (int i = 0; i < currentNotes.size(); i++) {
            if (currentNotes.get(i).getId() == note.getId()) {
                currentNotes.set(i, note);
                break;
            }
        }

        collectionConnections.get(details).setNotes(currentNotes);
    }

    public Collection fetchCollection(CollectionDetails details) {
        try {
            Response response = ClientBuilder.newClient(new ClientConfig())
                    .target(details.getServerURL())
                    .path("api/collections/" + details.getCollectionId())
                    .request(MediaType.APPLICATION_JSON)
                    .get();
            var col = response.readEntity(new GenericType<Collection>() {});
            col.setDetails(details);
            return col;
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch notes: " + e.getMessage());
        }
    }

    public Note getNote(CollectionDetails details, long id) {
        System.out.println("Fetching a note.");
        try {
            Response response = ClientBuilder.newClient(new ClientConfig())
                    .target(details.getServerURL())
                    .path("api/notes/" + id)
                    .request(MediaType.APPLICATION_JSON)
                    .get();
            return response.readEntity(Note.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch note: " + e.getMessage());
        }
    }
}
