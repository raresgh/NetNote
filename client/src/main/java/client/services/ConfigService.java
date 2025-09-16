package client.services;

import commons.CollectionDetails;
import client.models.ClientConfig;

import client.scenes.ApplicationShellCtrl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import commons.Collection;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * The ConfigService manages an internal `ClientConfig` instance that holds the current
 * configurations for which collections to fetch from.
 */
@Singleton
public class ConfigService {
    private static final String DEFAULT_SERVER_URL = "http://localhost:8080/";
    String currentLanguage = "";
    private static final String CONFIG_FILE_PATH = "config.json";

    @Inject
    private Provider<ApplicationShellCtrl> applicationShellCtrlProvider;

    private final ObjectMapper objectMapper;
    private final ClientConfig clientConfig;

    public ConfigService() {
        this.objectMapper = new ObjectMapper();
        this.clientConfig = new ClientConfig();
    }

    public void checkConfig(Injector injector) throws IOException {
        var current = injector.getInstance(ConfigService.class);


        var collections = current.getCollectionDetailsList();
        var iterator = collections.iterator();

        var defaultCollection = current.getDefaultCollectionDetails();
        WebTarget target = ClientBuilder.newClient(new org.glassfish.jersey.client.ClientConfig())
                .target(defaultCollection.getServerURL()
                        + "api/collections/"
                        + defaultCollection.getCollectionId());
        try (Response response = target.request(MediaType.APPLICATION_JSON).get()){
            if (response.getStatus() < 200 || response.getStatus() >= 300) {
                current.setDefaultCollectionDetails(null);
            }
        } catch (Exception e) {
            current.setDefaultCollectionDetails(null);
        }

        while (iterator.hasNext()) {
            var collection = iterator.next();

            target = ClientBuilder.newClient(new org.glassfish.jersey.client.ClientConfig())
                    .target(collection.getServerURL()
                            + "api/collections/"
                            + collection.getCollectionId());
            try (Response response = target.request(MediaType.APPLICATION_JSON).get()){
                if (response.getStatus() < 200 || response.getStatus() >= 300) {
                    iterator.remove();
                }
            } catch (Exception e) {
                iterator.remove();
            }
        }

        current.setCollectionDetailsList(collections);
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(CONFIG_FILE_PATH), current.clientConfig);

        if (current.getDefaultCollectionDetails() == null || current.getCollectionDetailsList().isEmpty()) {
            File configFile = new File(CONFIG_FILE_PATH);
            if (configFile.exists()) {
                configFile.delete();
            }
            loadConfig(injector);
            return;
        }
    }

    public void showConfigDialog(Injector injector) throws IOException {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        ResourceBundle resourceBundle = ResourceBundle.getBundle("client.languages.lang", new Locale("en"));
        alert.setTitle(resourceBundle.getString("configDialog.title"));
        alert.setHeaderText(resourceBundle.getString("configDialog.header") + DEFAULT_SERVER_URL + "')?'");

        ButtonType buttonYes = new ButtonType(resourceBundle.getString("configDialog.yes"));
        ButtonType buttonNo = new ButtonType(resourceBundle.getString("configDialog.no"), ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(buttonYes, buttonNo);

        var result = alert.showAndWait();
        if (result.isPresent() && result.get() == buttonYes) {

            WebTarget target = ClientBuilder.newClient(new org.glassfish.jersey.client.ClientConfig())
                    .target(DEFAULT_SERVER_URL + "api/collections" + "/");

            try (Response response = target.request(MediaType.APPLICATION_JSON).get()) {
                String responseBody = response.readEntity(String.class);
                Collection[] collections = objectMapper.readValue(responseBody, Collection[].class);

                if (collections.length == 0 || response.getStatus() != 200) {
                    Collection collection = new Collection();

                    collection.setName("Default Collection");
                    collection.setNotes(List.of());

                    target = ClientBuilder.newClient(new org.glassfish.jersey.client.ClientConfig())
                            .target(DEFAULT_SERVER_URL + "api/collections" + "/");

                    collection = target
                            .request(MediaType.APPLICATION_JSON)
                            .post(Entity.entity(collection, MediaType.APPLICATION_JSON), Collection.class);

                    createDefaultConfig(injector, DEFAULT_SERVER_URL, collection.getId());
                } else {
                    createDefaultConfig(injector, DEFAULT_SERVER_URL, collections[0].getId());
                }

            } catch (Exception e) {
                System.err.println("Error interacting with the default server, make sure springboot app is running." + e.getMessage());
                e.printStackTrace();
            }

        } else {
            System.exit(0);
        }
    }

    /**
     * Loads the client configuration and updates the dependency injected instance.
     *
     * @param injector the dependency injection instance used for further configuration and
     *                 initialization of the ConfigService
     * @throws IOException if an error occurs while reading or writing the configuration file
     */
    public void loadConfig(Injector injector) throws IOException {
        try {

        File jsonFile = new File(CONFIG_FILE_PATH);

        if (!jsonFile.exists()) {
            showConfigDialog(injector);
        }

        ClientConfig temp = new ClientConfig();

        try {
            temp = objectMapper.readValue(jsonFile, ClientConfig.class);
            if (
                    temp.getDefaultCollectionDetails() == null ||
                    temp.getCollectionDetailsList().isEmpty()
            ) {
                jsonFile.delete();
                showConfigDialog(injector);
            }
        } catch (IOException e) {
            jsonFile.delete();
            showConfigDialog(injector);
        }

        temp = objectMapper.readValue(jsonFile, ClientConfig.class);
        currentLanguage = temp.getCurrentLanguage();
        var injectorConfig = injector.getInstance(ConfigService.class);
        injectorConfig.setCollectionDetailsList(temp.getCollectionDetailsList());
        injectorConfig.setDefaultCollectionDetails(temp.getDefaultCollectionDetails());
        } catch (IOException e) {
            System.err.println("Failed to load the client configuration: + " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Returns the current language
     * @return String
     */
    public String getCurrentLanguage() {
        return currentLanguage;
    }

    /**
     * Writes the current language back into the config file
     * @param language String
     * @throws IOException if an error occurs while reading or writing the configuration file
     * I used AI to figure out how to write with white spaces and new lines as YouTube didn't tell me:)
     */
    public void writeCurrentLanguage(String language) throws IOException {
        File jsonFile = new File(CONFIG_FILE_PATH);
        ClientConfig config = objectMapper.readValue(jsonFile, ClientConfig.class);
        config.setCurrentLanguage(language);
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(jsonFile, config);
    }

    /**
     * Loads the client configuration and updates the dependency injected instance.
     *
     * @param injector the dependency injection instance used for further configuration and
     *                 initialization of the ConfigService
     * @param path the path for the config file
     * @throws IOException if an error occurs while reading or writing the configuration file
     */
    public void loadConfig(Injector injector, String path) throws IOException {
        try {

            File jsonFile = new File(path);

            if (!jsonFile.exists()) {
                createDefaultConfigCustomPath(injector, path);
            }

            var temp = objectMapper.readValue(jsonFile, ClientConfig.class);

            var injectorConfig = injector.getInstance(ConfigService.class);
            injectorConfig.setCollectionDetailsList(temp.getCollectionDetailsList());
            injectorConfig.setDefaultCollectionDetails(temp.getDefaultCollectionDetails());
        } catch (IOException e) {
            System.err.println("Failed to load the client configuration: + " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Creates a default configuration file if it does not already exist.
     * The default configuration includes empty collection details and a null defaultCollectionDetails.
     * The method writes the configuration to a JSON file at the default
     * path using a predefined `ObjectMapper`.
     *
     * @param injector the dependency injection instance used for further configuration or initialization
     * @throws IOException if there is an error during file creation or writing to the file system
     */
    public void createDefaultConfig(Injector injector) throws IOException {
        try {

        File jsonFile = new File(CONFIG_FILE_PATH);

        if (!jsonFile.exists()) {
            ClientConfig defaultConfig = new ClientConfig();

            objectMapper.writerWithDefaultPrettyPrinter().writeValue(jsonFile, defaultConfig);
        }
        } catch (IOException e) {
            System.err.println("Failed to create the default client configuration: + " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void createDefaultConfig(Injector injector, String URL) throws IOException {
        try {

            File jsonFile = new File(CONFIG_FILE_PATH);

            if (!jsonFile.exists()) {
                ClientConfig defaultConfig = new ClientConfig();

                CollectionDetails collectionDetails = new CollectionDetails();

                collectionDetails.setCollectionId(0L);
                collectionDetails.setServerURL(URL);

                defaultConfig.setDefaultCollectionDetails(collectionDetails);
                defaultConfig.setCollectionDetailsList(List.of(collectionDetails));

                objectMapper.writerWithDefaultPrettyPrinter().writeValue(jsonFile, defaultConfig);
            }
        } catch (IOException e) {
            System.err.println("Failed to create the default client configuration: + " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void createDefaultConfig(Injector injector, String URL, long id) throws IOException {
        System.out.println("CREATING DEFAULT CONFIG");
        try {

            File jsonFile = new File(CONFIG_FILE_PATH);

            if (!jsonFile.exists()) {
                ClientConfig defaultConfig = new ClientConfig();

                CollectionDetails collectionDetails = new CollectionDetails();

                collectionDetails.setCollectionId(id);
                collectionDetails.setServerURL(URL);

                defaultConfig.setDefaultCollectionDetails(collectionDetails);
                defaultConfig.setCollectionDetailsList(List.of(collectionDetails));

                objectMapper.writerWithDefaultPrettyPrinter().writeValue(jsonFile, defaultConfig);
            }
        } catch (IOException e) {
            System.err.println("Failed to create the default client configuration: + " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Creates a default configuration file if it does not already exist.
     * The default configuration includes empty collection details and a null defaultCollectionDetails.
     * The method writes the configuration to a JSON file at a custom
     * path using a predefined `ObjectMapper`.
     *
     * @param injector the dependency injection instance used for further configuration or initialization
     * @param path the custom path at which to create the configuration
     * @throws IOException if there is an error during file creation or writing to the file system
     */
    public void createDefaultConfigCustomPath(Injector injector, String path) throws IOException {
        try {

            File jsonFile = new File(path);

            if (!jsonFile.exists()) {
                ClientConfig defaultConfig = new ClientConfig();

                objectMapper.writerWithDefaultPrettyPrinter().writeValue(jsonFile, defaultConfig);
            }
        } catch (IOException e) {
            System.err.println("Failed to create the default client configuration: + " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void addCollectionToConfig(CollectionDetails collectionDetails) {
        try {
            File jsonFile = new File(CONFIG_FILE_PATH);
            clientConfig.getCollectionDetailsList().add(collectionDetails);

            objectMapper.writerWithDefaultPrettyPrinter().writeValue(jsonFile, clientConfig);
        } catch (IOException e) {
            System.err.println("Failed to add the collection to the client configuration: + " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void removeCollectionFromConfig(CollectionDetails collectionDetails) {
        try {
            File jsonFile = new File(CONFIG_FILE_PATH);
            clientConfig.getCollectionDetailsList().remove(collectionDetails);

            objectMapper.writerWithDefaultPrettyPrinter().writeValue(jsonFile, clientConfig);
        } catch (IOException e) {
            System.err.println("Failed to add the collection to the client configuration: + " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void setDefaultCollection(CollectionDetails collectionDetails) {
        try{
            File jsonFile = new File(CONFIG_FILE_PATH);
            clientConfig.setDefaultCollectionDetails(collectionDetails);

            objectMapper.writerWithDefaultPrettyPrinter().writeValue(jsonFile, clientConfig);
        } catch (IOException e){
            System.err.println("Failed to change default collection details: + " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Retrieves the default collection details from the configuration.
     *
     * @return an instance of CollectionDetails containing information about the default collection
     */
    public CollectionDetails getDefaultCollectionDetails() {
        return clientConfig.getDefaultCollectionDetails();
    }

    /**
     * Retrieves the list of collection details from the client configuration.
     *
     * @return a list of CollectionDetails objects representing individual collections
     */
    public List<CollectionDetails> getCollectionDetailsList() {
        return clientConfig.getCollectionDetailsList();
    }

    /**
     * Sets the list of collection details in the client configuration.
     *
     * @param collectionDetailsList a list of CollectionDetails objects representing the individual collections
     */
    public void setCollectionDetailsList(List<CollectionDetails> collectionDetailsList) {
        this.clientConfig.setCollectionDetailsList(collectionDetailsList);
    }

    /**
     * Sets the default collection details in the client configuration.
     *
     * @param defaultCollectionDetails an instance of CollectionDetails representing
     *                                  the default collection to be set
     */
    public void setDefaultCollectionDetails(CollectionDetails defaultCollectionDetails) {
        this.clientConfig.setDefaultCollectionDetails(defaultCollectionDetails);
    }
}
