package client.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Singleton;
import commons.Collection;
import commons.Note;
import commons.SelectionMessage;
import jakarta.websocket.*;

import java.io.IOException;
import java.net.URI;

@Singleton
@ClientEndpoint
public class SyncService {
    private final ObjectMapper mapper = new ObjectMapper();
    private Session session;

    public SyncService() {}

    @SuppressWarnings("unused")
    @OnOpen
    public void onOpen(Session session) {
        this.session = session;
        System.out.println("Connected to server");
    }

    @SuppressWarnings("unused")
    @OnMessage
    public void onMessage(String message) throws JsonProcessingException {
//        System.out.println("Received message: " + message);

        if(message.startsWith(Collection.class.getSimpleName())) {
            message = message.substring(Collection.class.getSimpleName().length());
            Collection collection = mapper.readValue(message, Collection.class);
            syncCollection(collection);
        } else if(message.startsWith(Note.class.getSimpleName())) {
            message = message.substring(Note.class.getSimpleName().length());
            Note note = mapper.readValue(message, Note.class);
            syncNote(note);
        } else {
            System.err.println("Message is not a Collection or Note !! \n " + message);
        }
    }

    @SuppressWarnings("unused")
    @OnClose
    public void onClose(Session session, CloseReason closeReason) {
        System.out.println("Session closed: " + closeReason);
    }

    public void initialize(String serverUrl, long collectionId){
        try {
            String wsUri = serverUrl.replace("http", "ws").concat("sync");
            WebSocketContainer container = ContainerProvider.getWebSocketContainer();
            container.connectToServer(this, new URI(wsUri));
            sendSelectionToServer(collectionId, -1L);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Method should be called when a collection level change has happened
     * i.e. collection title changed, notes added/deleted from collection,
     * note title change (since it's seen in the side menu)
     */
    public void syncCollection(Collection collection){

    }

    /**
     * Method should be called when a note level change has happened
     * i.e. note content change
     */
    public void syncNote(Note note){

    }

    public void sendSelectionToServer(long collectionId, long noteId){
        SelectionMessage message = new SelectionMessage(collectionId, noteId);
        try {
            String messageJson = mapper.writeValueAsString(message);
            session.getBasicRemote().sendText(messageJson);
            } catch (Exception e) {
                e.printStackTrace();
        }
    }

    public void closeWebSocketConnection() throws IOException {
        if(session != null && session.isOpen()) {
            session.close();
            System.out.println("connection closed");
        } else {
            System.out.println("could not close websocket connection (session either does not exist or is closed)");
        }
    }
}

